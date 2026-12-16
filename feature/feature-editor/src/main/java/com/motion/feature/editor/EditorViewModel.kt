package com.motion.feature.editor

import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motion.core.model.BlendMode
import com.motion.core.model.Composition
import com.motion.core.model.Effect
import com.motion.core.model.EffectType
import com.motion.core.model.ImageLayer
import com.motion.core.model.Keyframe
import com.motion.core.model.Layer
import com.motion.core.model.LayerType
import com.motion.core.model.Mask
import com.motion.core.model.MaskMode
import com.motion.core.model.MaskPoint
import com.motion.core.model.NullLayer
import com.motion.core.model.Project
import com.motion.core.model.Property
import com.motion.core.model.ShapeLayer
import com.motion.core.model.ShapeType
import com.motion.core.model.TextAlign
import com.motion.core.model.TextLayer
import com.motion.core.model.Transform
import com.motion.core.imports.ImportManager
import com.motion.core.imports.ImportResult
import com.motion.core.imports.MediaSubtype
import com.motion.core.media.ImageDecoder
import com.motion.core.media.VideoDecoder
import com.motion.core.model.VideoLayer
import com.motion.core.storage.AssetManager
import com.motion.core.storage.ProjectRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Reduces [EditorIntent]s into [EditorState] and persists every structural edit
 * (layers, transforms, keyframes, effects, masks) to the project repository.
 */
class EditorViewModel(
    private val projectRepository: ProjectRepository,
    private val assetManager: AssetManager,
    private val importManager: ImportManager,
    private val imageDecoder: ImageDecoder,
    private val videoDecoder: VideoDecoder,
) : ViewModel() {

    private val _state = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    private var playbackJob: Job? = null

    fun load(projectId: String) {
        viewModelScope.launch {
            val stored = projectRepository.getById(projectId)
            val needsSeed = stored != null && stored.activeComposition?.layers.isNullOrEmpty()
            val project = if (needsSeed && stored != null) seed(stored) else stored
            if (project != null && needsSeed) projectRepository.upsert(project)
            val mediaPaths = assetManager.forProject(projectId).associate { it.id to it.uriOrPath }
            _state.update {
                it.copy(
                    projectId = projectId,
                    project = project,
                    loading = false,
                    selectedLayerId = project?.activeComposition?.layers?.lastOrNull()?.id,
                    playheadMs = 0L,
                    mediaPaths = mediaPaths,
                    message = if (project == null) "Project not found" else null,
                )
            }
        }
    }

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.SelectLayer -> _state.update { it.copy(selectedLayerId = intent.layerId) }
            is EditorIntent.Seek -> _state.update { it.copy(playheadMs = intent.timeMs.coerceIn(0L, it.durationMs)) }
            is EditorIntent.StepFrames -> _state.update {
                it.copy(playheadMs = (it.playheadMs + intent.frames * it.frameMs).coerceIn(0L, it.durationMs))
            }
            is EditorIntent.TogglePlayback -> togglePlayback()
            is EditorIntent.SetZoom -> _state.update { it.copy(timelineZoom = intent.zoom.coerceIn(0.25f, 8f)) }
            is EditorIntent.SelectPanel -> _state.update { it.copy(panel = intent.panel) }
            is EditorIntent.SelectProperty -> _state.update { it.copy(selectedProperty = intent.property) }
            is EditorIntent.ToggleSafeFrame -> _state.update { it.copy(showSafeFrame = !it.showSafeFrame) }
            is EditorIntent.ToggleGpuPreview -> _state.update { it.copy(useGpuPreview = !it.useGpuPreview) }
            is EditorIntent.AddLayer -> addLayer(intent.type)
            is EditorIntent.ImportMedia -> importMedia(intent.uri)
            is EditorIntent.DeleteLayer -> deleteLayer(intent.layerId)
            is EditorIntent.DuplicateLayer -> duplicateLayer(intent.layerId)
            is EditorIntent.RenameLayer -> updateLayer(intent.layerId) { copyWith(name = intent.name) }
            is EditorIntent.MoveLayer -> moveLayer(intent.layerId, intent.direction)
            is EditorIntent.ToggleLayerEnabled -> updateLayer(intent.layerId) { copyWith(enabled = !enabled) }
            is EditorIntent.SetBlendMode -> updateLayer(intent.layerId) { copyWith(blendMode = intent.mode) }
            is EditorIntent.SetLayerTiming -> updateLayer(intent.layerId) {
                copyWith(
                    startTimeMs = intent.startMs.coerceAtLeast(0L),
                    durationMs = intent.durationMs.coerceAtLeast(100L),
                )
            }
            is EditorIntent.NudgeTransform -> nudgeTransform(intent)
            is EditorIntent.SetPropertyValue -> setPropertyValue(intent)
            is EditorIntent.SetKeyframe -> setKeyframe(intent)
            is EditorIntent.RemoveKeyframe -> removeKeyframe(intent)
            is EditorIntent.ClearKeyframes -> clearKeyframes(intent)
            is EditorIntent.SetKeyframeEasing -> setKeyframeEasing(intent)
            is EditorIntent.UpdateText -> updateLayer(intent.layerId) {
                if (this is TextLayer) copy(text = intent.text) else this
            }
            is EditorIntent.UpdateTextStyle -> updateLayer(intent.layerId) {
                if (this !is TextLayer) return@updateLayer this
                copy(
                    fontSize = intent.fontSize ?: fontSize,
                    fillColor = intent.fillColor ?: fillColor,
                    strokeWidth = intent.strokeWidth ?: strokeWidth,
                )
            }
            is EditorIntent.UpdateShape -> updateLayer(intent.layerId) {
                if (this !is ShapeLayer) return@updateLayer this
                copy(
                    shape = intent.shape ?: shape,
                    width = intent.width ?: width,
                    height = intent.height ?: height,
                    radius = intent.radius ?: radius,
                    fillColor = intent.fillColor ?: fillColor,
                )
            }
            is EditorIntent.AddEffect -> addEffect(intent.layerId, intent.type)
            is EditorIntent.RemoveEffect -> updateLayer(intent.layerId) {
                copyWith(effects = effects.filterNot { it.id == intent.effectId })
            }
            is EditorIntent.ToggleEffect -> updateLayer(intent.layerId) {
                copyWith(
                    effects = effects.map { if (it.id == intent.effectId) it.copy(enabled = !it.enabled) else it },
                )
            }
            is EditorIntent.SetEffectIntensity -> updateLayer(intent.layerId) {
                copyWith(
                    effects = effects.map {
                        if (it.id == intent.effectId) it.copy(intensity = intent.intensity) else it
                    },
                )
            }
            is EditorIntent.AddMask -> addMask(intent.layerId, intent.mode)
            is EditorIntent.RemoveMask -> updateLayer(intent.layerId) {
                copyWith(masks = masks.filterNot { it.id == intent.maskId })
            }
            is EditorIntent.SetMaskFeather -> updateLayer(intent.layerId) {
                copyWith(
                    masks = masks.map { if (it.id == intent.maskId) it.copy(feather = intent.feather) else it },
                )
            }
            is EditorIntent.SetMaskInverted -> updateLayer(intent.layerId) {
                copyWith(
                    masks = masks.map { if (it.id == intent.maskId) it.copy(inverted = intent.inverted) else it },
                )
            }
            is EditorIntent.DismissMessage -> _state.update { it.copy(message = null) }
        }
    }

    private fun togglePlayback() {
        val playing = !_state.value.isPlaying
        _state.update { it.copy(isPlaying = playing) }
        playbackJob?.cancel()
        if (!playing) return
        playbackJob = viewModelScope.launch {
            while (_state.value.isPlaying) {
                val current = _state.value
                delay(current.frameMs)
                val next = current.playheadMs + current.frameMs
                _state.update { it.copy(playheadMs = if (next > it.durationMs) 0L else next) }
            }
        }
    }

    /**
     * Copies a picked image / video into app storage, registers the asset and
     * turns it into a layer scaled to fit the composition.
     */
    private fun importMedia(uri: Uri) {
        val projectId = _state.value.projectId
        if (projectId.isBlank()) return
        _state.update { it.copy(importing = true) }
        viewModelScope.launch {
            val result = runCatching { importManager.import(uri) }.getOrNull()
            when (result) {
                is ImportResult.Media -> when (result.mimeSubtype) {
                    MediaSubtype.Image -> importImage(projectId, uri, result)
                    MediaSubtype.Video -> importVideo(projectId, uri, result)
                    MediaSubtype.Audio -> _state.update {
                        it.copy(message = "Audio layers are not supported yet")
                    }
                }
                is ImportResult.Failure -> _state.update { it.copy(message = result.message) }
                is ImportResult.Subtitle -> _state.update {
                    it.copy(message = "Use the subtitle editor to import .srt/.vtt/.ass files")
                }
                null -> _state.update { it.copy(message = "Could not read the picked file") }
            }
            _state.update { it.copy(importing = false) }
        }
    }

    private suspend fun importImage(projectId: String, uri: Uri, result: ImportResult.Media) {
        val composition = _state.value.composition ?: return
        val entity = runCatching {
            assetManager.import(projectId, uri, result.fileName, result.mimeType, result.sizeBytes)
        }.getOrElse {
            _state.update { state -> state.copy(message = "Could not save the image") }
            return
        }
        val bitmap = imageDecoder.decode(entity.uriOrPath)
        val layer = ImageLayer(
            name = entity.fileName.substringBeforeLast('.'),
            startTimeMs = alignedStart(),
            durationMs = defaultLayerDuration(composition),
            transform = fittedTransform(composition, bitmap?.width ?: 0, bitmap?.height ?: 0),
            assetId = entity.id,
            sourceWidth = bitmap?.width ?: 0,
            sourceHeight = bitmap?.height ?: 0,
        )
        commitImported(layer, entity.id, entity.uriOrPath, "Image added")
    }

    private suspend fun importVideo(projectId: String, uri: Uri, result: ImportResult.Media) {
        val composition = _state.value.composition ?: return
        val entity = runCatching {
            assetManager.import(projectId, uri, result.fileName, result.mimeType, result.sizeBytes)
        }.getOrElse {
            _state.update { state -> state.copy(message = "Could not save the video") }
            return
        }
        val info = probeVideo(entity.uriOrPath)
        val start = alignedStart()
        val duration = if (info.durationMs > 0L) {
            (info.durationMs - (start - _state.value.playheadMs)).coerceIn(500L, composition.durationMs - start)
        } else {
            defaultLayerDuration(composition)
        }
        val layer = VideoLayer(
            name = entity.fileName.substringBeforeLast('.'),
            startTimeMs = start,
            durationMs = duration,
            transform = fittedTransform(composition, info.width, info.height),
            assetId = entity.id,
            sourceWidth = info.width,
            sourceHeight = info.height,
            fps = info.fps,
            loop = false,
        )
        commitImported(layer, entity.id, entity.uriOrPath, "Video added (${duration / 1000}s)")
    }

    private fun commitImported(layer: Layer, assetId: String, path: String, message: String) {
        mutateLayers { it + layer }
        _state.update {
            it.copy(
                selectedLayerId = layer.id,
                panel = EditorPanel.Properties,
                mediaPaths = it.mediaPaths + (assetId to path),
                message = message,
            )
        }
    }

    private fun alignedStart(): Long = (_state.value.playheadMs / 100L) * 100L

    private fun defaultLayerDuration(composition: Composition): Long =
        (composition.durationMs - alignedStart()).coerceIn(1_000L, 10_000L)

    private fun fittedTransform(composition: Composition, sourceWidth: Int, sourceHeight: Int): Transform {
        val scale = if (sourceWidth > 0 && sourceHeight > 0) {
            minOf(
                composition.width.toFloat() / sourceWidth,
                composition.height.toFloat() / sourceHeight,
            ).coerceAtMost(1f)
        } else {
            1f
        }
        return Transform(
            positionX = Property(composition.width / 2f),
            positionY = Property(composition.height / 2f),
            scaleX = Property(scale),
            scaleY = Property(scale),
        )
    }

    private data class VideoInfo(val width: Int, val height: Int, val durationMs: Long, val fps: Float)

    private fun probeVideo(path: String): VideoInfo {
        val retriever = MediaMetadataRetriever()
        return runCatching {
            retriever.setDataSource(path)
            VideoInfo(
                width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0,
                height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0,
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L,
                fps = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)?.toFloatOrNull() ?: 30f,
            )
        }.getOrElse { VideoInfo(0, 0, 0L, 30f) }.also { retriever.release() }
    }

    private fun addLayer(type: LayerType) {
        val state = _state.value
        val composition = state.composition ?: return
        val layer = newLayer(type, composition, state.playheadMs)
        mutateLayers { it + layer }
        _state.update { it.copy(selectedLayerId = layer.id, panel = EditorPanel.Properties) }
    }

    private fun newLayer(type: LayerType, composition: Composition, playheadMs: Long): Layer {
        val start = (playheadMs / 100L) * 100L
        val duration = (composition.durationMs - start).coerceIn(1_000L, 10_000L)
        val transform = Transform(
            positionX = Property(composition.width / 2f),
            positionY = Property(composition.height / 2f),
            scaleX = Property(1f),
            scaleY = Property(1f),
        )
        return when (type) {
            LayerType.Shape -> ShapeLayer(
                startTimeMs = start,
                durationMs = duration,
                transform = transform,
                shape = ShapeType.Rectangle,
                width = composition.width * 0.4f,
                height = composition.width * 0.4f,
                radius = 24f,
                fillColor = 0xFF7C5CFF,
            )
            LayerType.Text -> TextLayer(
                startTimeMs = start,
                durationMs = duration,
                transform = transform,
                text = "Zero Motion",
                fontSize = composition.height * 0.08f,
                textAlign = TextAlign.Center,
            )
            LayerType.Image -> ImageLayer(startTimeMs = start, durationMs = duration, transform = transform)
            LayerType.Video -> VideoLayer(startTimeMs = start, durationMs = duration, transform = transform)
            LayerType.Null -> NullLayer(startTimeMs = start, durationMs = duration, transform = transform)
        }
    }

    private fun deleteLayer(layerId: String) {
        mutateLayers { layers -> layers.filterNot { it.id == layerId } }
        _state.update { state ->
            if (state.selectedLayerId != layerId) {
                state
            } else {
                state.copy(selectedLayerId = state.layers.firstOrNull { it.id != layerId }?.id)
            }
        }
    }

    private fun duplicateLayer(layerId: String) {
        val layer = _state.value.layers.firstOrNull { it.id == layerId } ?: return
        val copy = layer.copyWith(name = "${layer.name} copy").withNewId()
        mutateLayers { it + copy }
        _state.update { it.copy(selectedLayerId = copy.id) }
    }

    private fun moveLayer(layerId: String, direction: Int) {
        mutateLayers { layers ->
            val index = layers.indexOfFirst { it.id == layerId }
            if (index < 0) return@mutateLayers layers
            val target = (index + direction).coerceIn(0, layers.lastIndex)
            if (target == index) return@mutateLayers layers
            layers.toMutableList().apply { add(target, removeAt(index)) }
        }
    }

    private fun updateLayer(layerId: String, block: Layer.() -> Layer) {
        if (_state.value.layers.none { it.id == layerId }) {
            _state.update { it.copy(message = "Select a layer first") }
            return
        }
        mutateLayers { layers -> layers.map { if (it.id == layerId) block(it) else it } }
    }

    private fun mutateLayers(block: (List<Layer>) -> List<Layer>) {
        val state = _state.value
        val project = state.project ?: return
        val composition = state.composition ?: return
        val updated = composition.copy(layers = block(composition.layers))
        persist(project.withComposition(updated))
    }

    private fun persist(project: Project) {
        _state.update { it.copy(project = project) }
        viewModelScope.launch { projectRepository.upsert(project) }
    }

    private fun nudgeTransform(intent: EditorIntent.NudgeTransform) {
        val timeMs = _state.value.playheadMs
        updateLayer(intent.layerId) {
            val transform = transform
            withProperty(
                AnimatableProperty.PositionX,
                transform.positionX.edited(transform.positionX.valueAt(timeMs) + intent.dx, timeMs),
            ).withProperty(
                AnimatableProperty.PositionY,
                transform.positionY.edited(transform.positionY.valueAt(timeMs) + intent.dy, timeMs),
            ).withProperty(
                AnimatableProperty.ScaleX,
                transform.scaleX.edited(transform.scaleX.valueAt(timeMs) * intent.scaleFactor, timeMs),
            ).withProperty(
                AnimatableProperty.ScaleY,
                transform.scaleY.edited(transform.scaleY.valueAt(timeMs) * intent.scaleFactor, timeMs),
            ).withProperty(
                AnimatableProperty.Rotation,
                transform.rotation.edited(transform.rotation.valueAt(timeMs) + intent.rotationDelta, timeMs),
            )
        }
    }

    private fun setPropertyValue(intent: EditorIntent.SetPropertyValue) {
        val timeMs = _state.value.playheadMs
        updateLayer(intent.layerId) {
            withProperty(intent.property, propertyOf(intent.property).edited(intent.value, timeMs))
        }
    }

    private fun setKeyframe(intent: EditorIntent.SetKeyframe) {
        updateLayer(intent.layerId) {
            val current = propertyOf(intent.property)
            val keyframes = current.keyframes
                .filterNot { kotlin.math.abs(it.timeMs - intent.timeMs) < 1L }
                .plus(Keyframe(timeMs = intent.timeMs, value = intent.value))
                .sortedBy { it.timeMs }
            withProperty(intent.property, current.copy(keyframes = keyframes))
        }
    }

    private fun removeKeyframe(intent: EditorIntent.RemoveKeyframe) {
        updateLayer(intent.layerId) {
            val current = propertyOf(intent.property)
            withProperty(
                intent.property,
                current.copy(keyframes = current.keyframes.filterIndexed { i, _ -> i != intent.index }),
            )
        }
    }

    private fun clearKeyframes(intent: EditorIntent.ClearKeyframes) {
        updateLayer(intent.layerId) {
            withProperty(intent.property, propertyOf(intent.property).copy(keyframes = emptyList()))
        }
    }

    private fun setKeyframeEasing(intent: EditorIntent.SetKeyframeEasing) {
        updateLayer(intent.layerId) {
            val current = propertyOf(intent.property)
            withProperty(
                intent.property,
                current.copy(
                    keyframes = current.keyframes.mapIndexed { i, keyframe ->
                        if (i == intent.index) keyframe.copy(easing = intent.easing) else keyframe
                    },
                ),
            )
        }
    }

    private fun addEffect(layerId: String, type: EffectType) {
        updateLayer(layerId) {
            copyWith(
                effects = effects + Effect(
                    id = Layer.newId("fx"),
                    name = type.name.replace(Regex("([a-z])([A-Z])"), "$1 $2"),
                    type = type,
                    parameters = defaultParameters(type),
                ),
            )
        }
        _state.update { it.copy(panel = EditorPanel.Effects) }
    }

    private fun addMask(layerId: String, mode: MaskMode) {
        updateLayer(layerId) {
            copyWith(
                masks = masks + Mask(
                    id = Layer.newId("mask"),
                    name = "Mask ${masks.size + 1}",
                    mode = mode,
                    points = listOf(
                        MaskPoint(0.2f, 0.2f),
                        MaskPoint(0.8f, 0.2f),
                        MaskPoint(0.8f, 0.8f),
                        MaskPoint(0.2f, 0.8f),
                    ),
                    feather = 8f,
                ),
            )
        }
        _state.update { it.copy(panel = EditorPanel.Masks) }
    }

    private fun seed(project: Project): Project {
        val composition = project.activeComposition ?: return project
        val seeded = composition.copy(
            layers = listOf(
                ShapeLayer(
                    name = "Backdrop",
                    durationMs = composition.durationMs,
                    transform = Transform(
                        positionX = Property(composition.width / 2f),
                        positionY = Property(composition.height / 2f),
                    ),
                    width = composition.width * 0.62f,
                    height = composition.height * 0.62f,
                    radius = 40f,
                    fillColor = 0xFF1E2130,
                ),
                TextLayer(
                    name = "Title",
                    durationMs = composition.durationMs,
                    transform = Transform(
                        positionX = Property(composition.width / 2f),
                        positionY = Property(composition.height / 2f),
                    ),
                    text = "Zero Motion",
                    fontSize = composition.height * 0.1f,
                    textAlign = TextAlign.Center,
                ),
            ),
        )
        return project.withComposition(seeded)
    }

    private companion object {
        fun defaultParameters(type: EffectType): Map<String, Float> = when (type) {
            EffectType.Blur -> mapOf("radius" to 12f)
            EffectType.Glow -> mapOf("radius" to 24f, "threshold" to 0.5f)
            EffectType.DropShadow -> mapOf("distance" to 8f, "softness" to 12f, "angle" to 120f)
            EffectType.ColorAdjust -> mapOf("brightness" to 0f, "contrast" to 0f, "saturation" to 0f)
            EffectType.ChromaticAberration -> mapOf("amount" to 2f)
            EffectType.Vignette -> mapOf("amount" to 0.4f)
            EffectType.Grain -> mapOf("amount" to 0.2f)
            EffectType.Fill -> mapOf("alpha" to 1f)
            EffectType.SubtitleOutline -> mapOf("width" to 2f)
        }
    }
}

internal fun Layer.propertyOf(property: AnimatableProperty): Property = when (property) {
    AnimatableProperty.PositionX -> transform.positionX
    AnimatableProperty.PositionY -> transform.positionY
    AnimatableProperty.ScaleX -> transform.scaleX
    AnimatableProperty.ScaleY -> transform.scaleY
    AnimatableProperty.Rotation -> transform.rotation
    AnimatableProperty.Opacity -> transform.opacity
    AnimatableProperty.AnchorX -> transform.anchorX
    AnimatableProperty.AnchorY -> transform.anchorY
}

internal fun Layer.withProperty(property: AnimatableProperty, value: Property): Layer {
    val transform = transform
    val updated = when (property) {
        AnimatableProperty.PositionX -> transform.copy(positionX = value)
        AnimatableProperty.PositionY -> transform.copy(positionY = value)
        AnimatableProperty.ScaleX -> transform.copy(scaleX = value)
        AnimatableProperty.ScaleY -> transform.copy(scaleY = value)
        AnimatableProperty.Rotation -> transform.copy(rotation = value)
        AnimatableProperty.Opacity -> transform.copy(opacity = value)
        AnimatableProperty.AnchorX -> transform.copy(anchorX = value)
        AnimatableProperty.AnchorY -> transform.copy(anchorY = value)
    }
    return copyWith(transform = updated)
}

/** Writes a static value, or updates the keyframe under the playhead when animated. */
internal fun Property.edited(value: Float, timeMs: Long): Property =
    if (keyframes.isEmpty()) {
        copy(value = value)
    } else {
        copy(
            keyframes = keyframes
                .filterNot { kotlin.math.abs(it.timeMs - timeMs) <= 16L }
                .plus(Keyframe(timeMs = timeMs, value = value))
                .sortedBy { it.timeMs },
        )
    }

internal fun Layer.copyWith(
    name: String = this.name,
    startTimeMs: Long = this.startTimeMs,
    durationMs: Long = this.durationMs,
    transform: Transform = this.transform,
    blendMode: BlendMode = this.blendMode,
    masks: List<Mask> = this.masks,
    effects: List<Effect> = this.effects,
    enabled: Boolean = this.enabled,
): Layer = when (this) {
    is ImageLayer -> copy(
        name = name, startTimeMs = startTimeMs, durationMs = durationMs, transform = transform,
        blendMode = blendMode, masks = masks, effects = effects, enabled = enabled,
    )
    is TextLayer -> copy(
        name = name, startTimeMs = startTimeMs, durationMs = durationMs, transform = transform,
        blendMode = blendMode, masks = masks, effects = effects, enabled = enabled,
    )
    is ShapeLayer -> copy(
        name = name, startTimeMs = startTimeMs, durationMs = durationMs, transform = transform,
        blendMode = blendMode, masks = masks, effects = effects, enabled = enabled,
    )
    is VideoLayer -> copy(
        name = name, startTimeMs = startTimeMs, durationMs = durationMs, transform = transform,
        blendMode = blendMode, masks = masks, effects = effects, enabled = enabled,
    )
    is NullLayer -> copy(
        name = name, startTimeMs = startTimeMs, durationMs = durationMs, transform = transform,
        blendMode = blendMode, masks = masks, effects = effects, enabled = enabled,
    )
}

internal fun Layer.withNewId(): Layer = when (this) {
    is ImageLayer -> copy(id = Layer.newId("img"))
    is TextLayer -> copy(id = Layer.newId("txt"))
    is ShapeLayer -> copy(id = Layer.newId("shp"))
    is VideoLayer -> copy(id = Layer.newId("vid"))
    is NullLayer -> copy(id = Layer.newId("nul"))
}
