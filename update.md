motion-app/
│
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/libs.versions.toml
│
├── app/                                                  # 🔹 Application shell
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/sample.jpg
│       ├── java/com/motion/app/
│       │   ├── MotionApp.kt
│       │   ├── MainActivity.kt
│       │   ├── navigation/
│       │   │   ├── AppNavGraph.kt
│       │   │   ├── EditorRoute.kt
│       │   │   ├── SubtitleRoute.kt
│       │   │   ├── RecapRoute.kt
│       │   │   ├── HtmlRenderRoute.kt
│       │   │   ├── AIAssistantRoute.kt
│       │   │   └── SettingsRoute.kt
│       │   └── di/
│       │       ├── AppModule.kt
│       │       ├── EngineModule.kt
│       │       ├── AIModule.kt
│       │       └── RepositoryModule.kt
│       └── res/values/{colors,strings,themes}.xml
│
├── ui/                                                   # 🎨 DESIGN SYSTEM (Atomic)
│   └── src/main/java/com/motion/ui/
│       │
│       ├── theme/                                        # Design tokens
│       │   ├── Color.kt
│       │   ├── Type.kt
│       │   ├── Shape.kt
│       │   ├── MotionTokens.kt                           # durations, easings
│       │   └── Theme.kt
│       │
│       ├── atoms/                                        # 🔸 ATOMS (indivisible)
│       │   ├── MotionButton.kt
│       │   ├── MotionIconButton.kt
│       │   ├── MotionText.kt
│       │   ├── MotionIcon.kt
│       │   ├── MotionChip.kt
│       │   ├── MotionBadge.kt
│       │   ├── MotionAvatar.kt
│       │   ├── MotionDivider.kt
│       │   ├── MotionSpinner.kt
│       │   └── MotionCheckbox.kt
│       │
│       ├── molecules/                                    # 🔹 MOLECULES (atoms → group)
│       │   ├── MotionSlider.kt                           # Slider + Label
│       │   ├── TimecodePicker.kt                         # HH:MM:SS,mmm
│       │   ├── WheelPicker.kt                            # Wheel scroll
│       │   ├── ColorPicker.kt                            # Color swatch + hex
│       │   ├── SearchBar.kt
│       │   ├── ToggleRow.kt
│       │   ├── SliderRow.kt
│       │   ├── DropdownRow.kt
│       │   ├── ProgressRing.kt
│       │   ├── DurationDisplay.kt
│       │   ├── EffectIconChip.kt
│       │   ├── TransitionIconChip.kt
│       │   └── GizmoHandleIcon.kt
│       │
│       ├── organisms/                                    # 🔺 ORGANISMS (molecules → group)
│       │   ├── MotionTopBar.kt
│       │   ├── MotionBottomBar.kt
│       │   ├── ConfirmationDialog.kt
│       │   ├── BottomSheetContainer.kt
│       │   ├── TimelineRuler.kt
│       │   ├── KeyframeMarker.kt
│       │   ├── EmptyState.kt
│       │   └── ErrorBanner.kt
│       │
│       └── templates/                                    # 🔷 TEMPLATES (page scaffolds)
│           ├── EditorScaffold.kt                         # preview + timeline
│           ├── ListScreenScaffold.kt                     # topbar + list
│           ├── ModalScaffold.kt                          # dialog container
│           └── WizardScaffold.kt                         # step-by-step
│
├── core/                                                 # 🔧 CORE LIBRARIES (18 modules)
│   │
│   ├── core-common/                                      # utils
│   │   └── src/main/java/com/motion/core/common/
│   │       ├── Dispatchers.kt
│   │       ├── Result.kt
│   │       ├── Logger.kt
│   │       ├── TimeProvider.kt
│   │       └── extensions/
│   │           ├── FloatExtensions.kt
│   │           ├── StringExtensions.kt
│   │           └── BitmapExtensions.kt
│   │
│   ├── core-model/                                       # data models (sub-package by domain)
│   │   └── src/main/java/com/motion/core/model/
│   │       ├── project/
│   │       │   ├── Project.kt
│   │       │   └── Composition.kt
│   │       ├── layer/
│   │       │   ├── Layer.kt
│   │       │   ├── ImageLayer.kt
│   │       │   ├── TextLayer.kt
│   │       │   ├── ShapeLayer.kt
│   │       │   ├── VideoLayer.kt
│   │       │   ├── NullLayer.kt
│   │       │   └── SubtitleLayer.kt
│   │       ├── transform/
│   │       │   ├── Transform.kt
│   │       │   └── BlendMode.kt
│   │       ├── animation/
│   │       │   ├── Keyframe.kt
│   │       │   ├── Property.kt
│   │       │   └── Easing.kt
│   │       ├── effect/
│   │       │   ├── Effect.kt
│   │       │   ├── EffectParam.kt
│   │       │   └── EffectType.kt
│   │       ├── transition/
│   │       │   ├── Transition.kt
│   │       │   ├── TransitionType.kt
│   │       │   └── TextAnimation.kt
│   │       ├── subtitle/
│   │       │   ├── SubtitleCue.kt
│   │       │   ├── SubtitleTrack.kt
│   │       │   ├── SubtitleStyle.kt
│   │       │   └── SubtitleFormat.kt
│   │       ├── touch/
│   │       │   ├── Selection.kt
│   │       │   ├── GizmoState.kt
│   │       │   └── SnapGuide.kt
│   │       ├── scene/
│   │       │   ├── Scene.kt
│   │       │   └── ScoredScene.kt
│   │       └── recap/
│   │           ├── RecapScene.kt
│   │           └── RecapStyle.kt
│   │
│   ├── core-engine/                                      # OpenGL ES renderer
│   │   └── src/main/java/com/motion/core/engine/
│   │       ├── RenderContext.kt
│   │       ├── RenderTarget.kt
│   │       ├── RenderGraph.kt
│   │       ├── CompositionRenderer.kt
│   │       ├── TextureLoader.kt
│   │       ├── gl/
│   │       │   ├── GLShader.kt
│   │       │   ├── GLProgram.kt
│   │       │   ├── GLTexture.kt
│   │       │   ├── GLFramebuffer.kt
│   │       │   └── shaders/
│   │       │       ├── compositing.glsl
│   │       │       ├── blur.glsl
│   │       │       ├── color_adjust.glsl
│   │       │       ├── glow.glsl
│   │       │       └── subtitle_outline.glsl
│   │       ├── compositor/
│   │       │   ├── LayerShaderProgram.kt
│   │       │   ├── LayerCompositor.kt
│   │       │   ├── MaskRenderer.kt
│   │       │   ├── MatrixUtil.kt
│   │       │   └── SubtitleRenderer.kt
│   │       ├── pipeline/
│   │       │   ├── EffectPipeline.kt
│   │       │   └── TransitionPipeline.kt
│   │       ├── subtitle/
│   │       │   ├── SubtitleTextureCache.kt
│   │       │   └── SubtitleLayoutEngine.kt
│   │       └── hit/
│   │           ├── GPUPickRenderer.kt
│   │           └── HitTestPass.kt
│   │
│   ├── core-animation/
│   │   └── src/main/java/com/motion/core/animation/
│   │       ├── Timeline.kt
│   │       ├── AnimationTrack.kt
│   │       ├── KeyframeEvaluator.kt
│   │       ├── Interpolator.kt
│   │       ├── EffectAnimator.kt
│   │       └── easing/
│   │           ├── LinearEasing.kt
│   │           ├── BezierEasing.kt
│   │           └── EasingPresets.kt
│   │
│   ├── core-media/
│   │   └── src/main/java/com/motion/core/media/
│   │       ├── ImageDecoder.kt
│   │       ├── VideoDecoder.kt
│   │       ├── AudioDecoder.kt
│   │       ├── TextRenderer.kt
│   │       ├── FontManager.kt
│   │       └── cache/
│   │           ├── TextureCache.kt
│   │           └── FrameCache.kt
│   │
│   ├── core-subtitle/
│   │   └── src/main/java/com/motion/core/subtitle/
│   │       ├── SubtitleRepository.kt
│   │       ├── SubtitleConstants.kt
│   │       ├── parser/
│   │       │   ├── SubtitleParser.kt
│   │       │   ├── SrtParser.kt
│   │       │   ├── VttParser.kt
│   │       │   ├── AssParser.kt
│   │       │   ├── ParserRegistry.kt
│   │       │   └── ParserException.kt
│   │       ├── serializer/
│   │       │   ├── SubtitleSerializer.kt
│   │       │   ├── SrtSerializer.kt
│   │       │   └── VttSerializer.kt
│   │       ├── timecode/
│   │       │   ├── TimecodeFormatter.kt
│   │       │   ├── TimecodeParser.kt
│   │       │   └── FpsTimecodeConverter.kt
│   │       ├── encoding/
│   │       │   ├── CharsetDetector.kt
│   │       │   └── BomStripper.kt
│   │       ├── validation/
│   │       │   ├── SubtitleValidator.kt
│   │       │   └── ValidationIssue.kt
│   │       └── operations/
│   │           ├── SubtitleEditor.kt
│   │           ├── TimeShiftOperation.kt
│   │           ├── AutoSplitOperation.kt
│   │           ├── AutoMergeOperation.kt
│   │           ├── SyncOperation.kt
│   │           └── SearchReplaceOperation.kt
│   │
│   ├── core-import/
│   │   └── src/main/java/com/motion/core/imports/
│   │       ├── ImportManager.kt
│   │       ├── ImportResult.kt
│   │       ├── picker/
│   │       │   ├── FilePickerLauncher.kt
│   │       │   ├── DocumentReader.kt
│   │       │   └── UriMetadataReader.kt
│   │       ├── subtitle/SrtImportHandler.kt
│   │       ├── media/MediaImportHandler.kt
│   │       └── effect/LutImportHandler.kt
│   │
│   ├── core-export/
│   │   └── src/main/java/com/motion/core/export/
│   │       ├── ExportEngine.kt
│   │       ├── ExportConfig.kt
│   │       ├── VideoEncoder.kt
│   │       ├── AudioEncoder.kt
│   │       ├── Muxer.kt
│   │       └── subtitle/
│   │           ├── SubtitleBurnInExporter.kt
│   │           └── SubtitleSidecarExporter.kt
│   │
│   ├── core-storage/
│   │   └── src/main/java/com/motion/core/storage/
│   │       ├── ProjectSerializer.kt
│   │       ├── ProjectRepository.kt
│   │       ├── AssetManager.kt
│   │       ├── SubtitleAssetStore.kt
│   │       └── db/
│   │           ├── ProjectDatabase.kt
│   │           ├── ProjectDao.kt
│   │           ├── SubtitleDao.kt
│   │           └── ProjectEntity.kt
│   │
│   ├── core-effects/                                     # 🎨 34 movie effects
│   │   └── src/main/java/com/motion/core/effects/
│   │       ├── EffectEngine.kt
│   │       ├── EffectChain.kt
│   │       ├── EffectContext.kt
│   │       ├── EffectRenderer.kt
│   │       ├── EffectParameter.kt
│   │       ├── EffectDescriptor.kt
│   │       ├── registry/
│   │       │   ├── EffectRegistry.kt
│   │       │   └── EffectCategory.kt
│   │       ├── color/
│   │       │   ├── BrightnessEffect.kt
│   │       │   ├── ContrastEffect.kt
│   │       │   ├── SaturationEffect.kt
│   │       │   ├── HueShiftEffect.kt
│   │       │   ├── TemperatureEffect.kt
│   │       │   ├── ColorBalanceEffect.kt
│   │       │   ├── LUTEffect.kt
│   │       │   └── ColorGradingEffect.kt
│   │       ├── blur/
│   │       │   ├── GaussianBlurEffect.kt
│   │       │   ├── MotionBlurEffect.kt
│   │       │   ├── RadialBlurEffect.kt
│   │       │   └── TiltShiftEffect.kt
│   │       ├── distort/
│   │       │   ├── WaveEffect.kt
│   │       │   ├── RippleEffect.kt
│   │       │   ├── BulgeEffect.kt
│   │       │   ├── TwirlEffect.kt
│   │       │   ├── MirrorEffect.kt
│   │       │   └── ShakeEffect.kt
│   │       ├── light/
│   │       │   ├── GlowEffect.kt
│   │       │   ├── LightLeakEffect.kt
│   │       │   ├── LensFlareEffect.kt
│   │       │   ├── BloomEffect.kt
│   │       │   └── VignetteEffect.kt
│   │       ├── stylize/
│   │       │   ├── VHSEffect.kt
│   │       │   ├── GlitchEffect.kt
│   │       │   ├── PixelateEffect.kt
│   │       │   ├── PosterizeEffect.kt
│   │       │   ├── FilmGrainEffect.kt
│   │       │   ├── HalftoneEffect.kt
│   │       │   └── ChromaticAberrationEffect.kt
│   │       ├── particle/
│   │       │   ├── SparkleEffect.kt
│   │       │   ├── SnowEffect.kt
│   │       │   ├── DustEffect.kt
│   │       │   └── ConfettiEffect.kt
│   │       └── shaders/
│   │           ├── brightness.glsl
│   │           ├── gaussian_blur.glsl
│   │           ├── chromatic.glsl
│   │           ├── glitch.glsl
│   │           └── vhs.glsl
│   │
│   ├── core-transitions/                                 # ✨ 21 transitions
│   │   └── src/main/java/com/motion/core/transitions/
│   │       ├── TransitionEngine.kt
│   │       ├── TransitionContext.kt
│   │       ├── TransitionProgress.kt
│   │       ├── registry/
│   │       │   ├── TransitionRegistry.kt
│   │       │   └── TransitionCategory.kt
│   │       ├── layer/
│   │       │   ├── FadeTransition.kt
│   │       │   ├── SlideTransition.kt
│   │       │   ├── WipeTransition.kt
│   │       │   ├── ZoomTransition.kt
│   │       │   ├── RotateTransition.kt
│   │       │   ├── PushTransition.kt
│   │       │   ├── CrossDissolveTransition.kt
│   │       │   └── MorphTransition.kt
│   │       ├── text/
│   │       │   ├── TextAnimator.kt
│   │       │   ├── CharacterSplitter.kt
│   │       │   ├── GlyphAnimator.kt
│   │       │   ├── TextTransitionPreset.kt
│   │       │   ├── TypewriterTransition.kt
│   │       │   ├── FadeInTextTransition.kt
│   │       │   ├── BlurInTextTransition.kt
│   │       │   ├── WaveTextTransition.kt
│   │       │   ├── ScrambleTextTransition.kt
│   │       │   ├── SplitTextTransition.kt
│   │       │   ├── GlitchTextTransition.kt
│   │       │   ├── SlideUpTextTransition.kt
│   │       │   ├── BounceTextTransition.kt
│   │       │   ├── WipeTextTransition.kt
│   │       │   ├── KaraokeTextTransition.kt
│   │       │   ├── NeonTextTransition.kt
│   │       │   └── HandwritingTransition.kt
│   │       └── shaders/
│   │           ├── wipe.glsl
│   │           ├── cross_dissolve.glsl
│   │           ├── morph.glsl
│   │           └── text_effects.glsl
│   │
│   ├── core-touch/                                       # ✋ gesture + gizmo
│   │   └── src/main/java/com/motion/core/touch/
│   │       ├── TouchEngine.kt
│   │       ├── TouchState.kt
│   │       ├── TouchConfig.kt
│   │       ├── gesture/
│   │       │   ├── GestureDetector.kt
│   │       │   ├── TapGesture.kt
│   │       │   ├── TransformGesture.kt
│   │       │   ├── DragGesture.kt
│   │       │   ├── SwipeGesture.kt
│   │       │   ├── StylusGesture.kt
│   │       │   ├── GestureEvent.kt
│   │       │   └── GestureRecognizer.kt
│   │       ├── transform/
│   │       │   ├── TransformGizmo.kt
│   │       │   ├── GizmoHandle.kt
│   │       │   ├── HandleHitTester.kt
│   │       │   ├── TransformMath.kt
│   │       │   └── AnchorPoint.kt
│   │       ├── selection/
│   │       │   ├── SelectionManager.kt
│   │       │   ├── SelectionBox.kt
│   │       │   ├── HitTester.kt
│   │       │   └── SelectionOverlay.kt
│   │       ├── snap/
│   │       │   ├── SnapEngine.kt
│   │       │   ├── SnapGuide.kt
│   │       │   ├── SnapTarget.kt
│   │       │   └── MagneticSnap.kt
│   │       ├── canvas/
│   │       │   ├── CanvasViewport.kt
│   │       │   ├── ViewportTransform.kt
│   │       │   └── ZoomController.kt
│   │       ├── history/
│   │       │   ├── UndoStack.kt
│   │       │   └── TouchCommand.kt
│   │       └── feedback/
│   │           ├── HapticFeedback.kt
│   │           └── GestureSoundFeedback.kt
│   │
│   ├── core-ai/                                          # 🤖 AI abstraction
│   │   └── src/main/java/com/motion/core/ai/
│   │       ├── AIService.kt
│   │       ├── AIProvider.kt
│   │       ├── AIConfig.kt
│   │       ├── AIMessage.kt
│   │       ├── AIException.kt
│   │       ├── AIResponse.kt
│   │       ├── AIProviderRegistry.kt
│   │       ├── model/
│   │       │   ├── ChatMessage.kt
│   │       │   ├── ChatRole.kt
│   │       │   ├── StreamChunk.kt
│   │       │   └── TokenUsage.kt
│   │       ├── streaming/
│   │       │   ├── StreamCollector.kt
│   │       │   └── StreamAdapter.kt
│   │       ├── prompt/
│   │       │   ├── PromptTemplate.kt
│   │       │   ├── PromptBuilder.kt
│   │       │   └── PromptLibrary.kt
│   │       ├── security/
│   │       │   ├── ApiKeyStore.kt
│   │       │   ├── ApiKeyValidator.kt
│   │       │   └── ProviderConnectionTest.kt
│   │       ├── usage/
│   │       │   ├── UsageTracker.kt
│   │       │   ├── QuotaManager.kt
│   │       │   └── CostCalculator.kt
│   │       ├── tools/
│   │       │   ├── AITool.kt
│   │       │   ├── ToolRegistry.kt
│   │       │   └── ToolCallResult.kt
│   │       └── retry/
│   │           ├── RetryPolicy.kt
│   │           └── CircuitBreaker.kt
│   │
│   ├── core-ai-providers/                                # 🔌 concrete providers
│   │   └── src/main/java/com/motion/core/ai/providers/
│   │       ├── openai/
│   │       │   ├── OpenAIProvider.kt
│   │       │   ├── OpenAIDto.kt
│   │       │   ├── OpenAIModels.kt
│   │       │   └── OpenAIStreamHandler.kt
│   │       ├── gemini/
│   │       │   ├── GeminiProvider.kt
│   │       │   ├── GeminiDto.kt
│   │       │   ├── GeminiModels.kt
│   │       │   └── GeminiStreamHandler.kt
│   │       ├── claude/
│   │       │   ├── ClaudeProvider.kt
│   │       │   ├── ClaudeDto.kt
│   │       │   └── ClaudeModels.kt
│   │       ├── local/
│   │       │   ├── OllamaProvider.kt
│   │       │   ├── LocalLLMProvider.kt
│   │       │   └── ModelDownloader.kt
│   │       └── custom/
│   │           └── OpenAICompatibleProvider.kt
│   │
│   ├── core-ai-features/                                 # 🎯 AI use cases
│   │   └── src/main/java/com/motion/core/ai/features/
│   │       ├── AutoSubtitleFeature.kt
│   │       ├── SubtitleTranslateFeature.kt
│   │       ├── SmartCropFeature.kt
│   │       ├── SceneDetectFeature.kt
│   │       ├── TextToSpeechFeature.kt
│   │       ├── SpeechToTextFeature.kt
│   │       ├── EffectSuggestFeature.kt
│   │       ├── TextRewriteFeature.kt
│   │       ├── StyleGenerateFeature.kt
│   │       ├── VideoSummarizeFeature.kt
│   │       └── RecapHighlightFeature.kt
│   │
│   ├── core-html-render/                                 # 🌐 HTML → video
│   │   └── src/main/java/com/motion/core/htmlrender/
│   │       ├── HtmlRenderEngine.kt
│   │       ├── HtmlRenderConfig.kt
│   │       ├── HtmlRenderResult.kt
│   │       ├── webview/
│   │       │   ├── HtmlWebView.kt
│   │       │   ├── WebViewFrameCapturer.kt
│   │       │   ├── VirtualTimeController.kt
│   │       │   ├── JsBridge.kt
│   │       │   └── WebViewAssetLoader.kt
│   │       ├── frame/
│   │       │   ├── FrameProducer.kt
│   │       │   ├── FrameQueue.kt
│   │       │   └── FrameThrottler.kt
│   │       ├── encoder/
│   │       │   ├── VideoEncoderPipeline.kt
│   │       │   ├── FrameToSurface.kt
│   │       │   └── HtmlMuxer.kt
│   │       ├── animation/
│   │       │   ├── CssAnimationDriver.kt
│   │       │   ├── WebAnimationsDriver.kt
│   │       │   ├── GsapDriver.kt
│   │       │   └── RemotionDriver.kt
│   │       ├── assets/
│   │       │   ├── TemplateLoader.kt
│   │       │   └── HtmlTemplate.kt
│   │       └── error/
│   │           └── HtmlRenderException.kt
│   │
│   └── core-recap/                                       # 🎬 recap scenes
│       └── src/main/java/com/motion/core/recap/
│           ├── RecapEngine.kt
│           ├── RecapConfig.kt
│           ├── RecapResult.kt
│           ├── scene/
│           │   ├── SceneDetector.kt
│           │   ├── Scene.kt
│           │   ├── SceneBoundary.kt
│           │   ├── SceneChangeAnalyzer.kt
│           │   └── SceneSegmenter.kt
│           ├── highlight/
│           │   ├── HighlightScorer.kt
│           │   ├── HighlightRule.kt
│           │   ├── AudioEnergyAnalyzer.kt
│           │   ├── MotionAnalyzer.kt
│           │   └── AiHighlightAdapter.kt
│           ├── builder/
│           │   ├── RecapBuilder.kt
│           │   ├── RecapTimeline.kt
│           │   ├── RecapTransition.kt
│           │   └── DurationOptimizer.kt
│           ├── export/
│           │   ├── RecapExporter.kt
│           │   └── RecapProjectGenerator.kt
│           └── model/
│               ├── RecapScene.kt
│               └── RecapStyle.kt
│
├── feature/                                              # 🎯 FEATURE MODULES (10)
│   │
│   ├── feature-editor/                                   # 🎬 main editor
│   │   └── src/main/java/com/motion/feature/editor/
│   │       ├── EditorScreen.kt                           # 🖼️ SCREEN
│   │       ├── EditorViewModel.kt
│   │       ├── EditorState.kt
│   │       ├── EditorIntent.kt
│   │       ├── organisms/                                # 🔺 ORGANISMS
│   │       │   ├── PreviewCanvas.kt
│   │       │   ├── PreviewSurfaceView.kt
│   │       │   ├── TimelinePanel.kt
│   │       │   ├── LayerListPanel.kt
│   │       │   ├── PropertiesPanel.kt
│   │       │   ├── EffectBrowser.kt
│   │       │   ├── MaskEditor.kt
│   │       │   ├── TransformGizmo.kt
│   │       │   └── EditorToolbar.kt
│   │       └── molecules/                                # 🔹 MOLECULES
│   │           ├── LayerListItem.kt
│   │           ├── TimelineScrubber.kt
│   │           ├── SubtitleOverlay.kt
│   │           ├── KeyframeEditor.kt
│   │           └── PlaybackControls.kt
│   │
│   ├── feature-subtitle/                                 # 📝 subtitle editor
│   │   └── src/main/java/com/motion/feature/subtitle/
│   │       ├── SubtitleEditorScreen.kt                   # 🖼️ SCREEN
│   │       ├── SubtitleEditorViewModel.kt
│   │       ├── SubtitleEditorState.kt
│   │       ├── SubtitleEditorIntent.kt
│   │       ├── organisms/
│   │       │   ├── CueListPanel.kt
│   │       │   ├── SubtitleStylePanel.kt
│   │       │   ├── SubtitleUploadSheet.kt
│   │       │   └── SyncToolPanel.kt
│   │       └── molecules/
│   │           ├── CueListItem.kt
│   │           ├── CueTextEditor.kt
│   │           ├── CueTimingEditor.kt
│   │           ├── CueTimelineRuler.kt
│   │           ├── NudgeButtons.kt
│   │           ├── FontPickerSheet.kt
│   │           ├── ColorPickerSheet.kt
│   │           ├── PositionGrid.kt
│   │           ├── TimeShiftDialog.kt
│   │           ├── AutoSplitDialog.kt
│   │           ├── AutoMergeDialog.kt
│   │           ├── SearchReplaceDialog.kt
│   │           ├── ValidationPanel.kt
│   │           ├── SubtitleExportDialog.kt
│   │           └── UploadProgressState.kt
│   │
│   ├── feature-projects/                                 # 📂 project browser
│   │   └── src/main/java/com/motion/feature/projects/
│   │       ├── ProjectsScreen.kt                         # 🖼️ SCREEN
│   │       ├── ProjectsViewModel.kt
│   │       └── molecules/
│   │           ├── ProjectCard.kt
│   │           └── NewProjectSheet.kt
│   │
│   ├── feature-export/                                   # 📤 export
│   │   └── src/main/java/com/motion/feature/export/
│   │       ├── ExportScreen.kt                           # 🖼️ SCREEN
│   │       ├── ExportViewModel.kt
│   │       └── molecules/
│   │           ├── ExportOptionsPanel.kt
│   │           ├── ExportProgress.kt
│   │           └── ExportResultSheet.kt
│   │
│   ├── feature-effects/                                  # 🎨 effects browser
│   │   └── src/main/java/com/motion/feature/effects/
│   │       ├── EffectsBrowserScreen.kt                   # 🖼️ SCREEN
│   │       ├── EffectsBrowserViewModel.kt
│   │       ├── EffectDetailScreen.kt
│   │       ├── organisms/
│   │       │   ├── ColorEffectsPanel.kt
│   │       │   ├── BlurEffectsPanel.kt
│   │       │   ├── DistortEffectsPanel.kt
│   │       │   ├── LightEffectsPanel.kt
│   │       │   ├── StylizeEffectsPanel.kt
│   │       │   └── ParticleEffectsPanel.kt
│   │       └── molecules/
│   │           ├── EffectSlider.kt
│   │           ├── EffectColorPicker.kt
│   │           ├── EffectKeyframeButton.kt
│   │           ├── EffectToggle.kt
│   │           └── EffectPreviewThumbnail.kt
│   │
│   ├── feature-transitions/                              # ✨ transitions browser
│   │   └── src/main/java/com/motion/feature/transitions/
│   │       ├── TransitionsBrowserScreen.kt               # 🖼️ SCREEN
│   │       ├── TransitionsViewModel.kt
│   │       ├── organisms/
│   │       │   ├── LayerTransitionPicker.kt
│   │       │   └── TextAnimationPicker.kt
│   │       └── molecules/
│   │           ├── TransitionDurationSlider.kt
│   │           ├── TextAnimationPreviewCard.kt
│   │           └── TextTimingControls.kt
│   │
│   ├── feature-touch-editor/                             # ✋ touch overlay
│   │   └── src/main/java/com/motion/feature/touch/
│   │       ├── TouchEditorOverlay.kt                     # 🖼️ SCREEN-level overlay
│   │       ├── TouchEditorViewModel.kt
│   │       ├── TouchEditorState.kt
│   │       ├── organisms/
│   │       │   ├── SelectionOverlayCompose.kt
│   │       │   ├── GizmoHandlesCompose.kt
│   │       │   └── SnapGuideOverlay.kt
│   │       ├── molecules/
│   │       │   ├── AnchorPointIndicator.kt
│   │       │   ├── RotationDial.kt
│   │       │   ├── CoordinateRuler.kt
│   │       │   ├── MultiSelectChip.kt
│   │       │   └── ContextMenuOverlay.kt
│   │       └── gestures/
│   │           ├── ComposeGestureBridge.kt
│   │           ├── TransformGestureDetector.kt
│   │           └── LayerDragHandler.kt
│   │
│   ├── feature-ai/                                       # 🤖 AI assistant
│   │   └── src/main/java/com/motion/feature/ai/
│   │       ├── AISettingsScreen.kt                       # 🖼️ SCREEN
│   │       ├── AIProviderListScreen.kt                   # 🖼️ SCREEN
│   │       ├── AIAssistantScreen.kt                      # 🖼️ SCREEN
│   │       ├── AIAssistantViewModel.kt
│   │       ├── AIAssistantState.kt
│   │       ├── organisms/
│   │       │   ├── ProviderSetupScreen.kt
│   │       │   ├── ChatInputBar.kt
│   │       │   ├── PromptSuggestions.kt
│   │       │   ├── ModelSelector.kt
│   │       │   ├── UsageDashboard.kt
│   │       │   └── LocalModelPanel.kt
│   │       └── molecules/
│   │           ├── ApiKeyInputField.kt
│   │           ├── ConnectionTestButton.kt
│   │           ├── ChatMessageBubble.kt
│   │           ├── StreamingTextDisplay.kt
│   │           ├── MessageActionBar.kt
│   │           ├── AIErrorBanner.kt
│   │           ├── RetryButton.kt
│   │           ├── CostEstimator.kt
│   │           ├── AutoSubtitlePanel.kt
│   │           ├── TranslateSubtitlePanel.kt
│   │           ├── SmartCropPanel.kt
│   │           ├── EffectSuggestPanel.kt
│   │           ├── TextRewritePanel.kt
│   │           └── SceneDetectPanel.kt
│   │
│   ├── feature-html-render/                              # 🌐 HTML → video
│   │   └── src/main/java/com/motion/feature/htmlrender/
│   │       ├── HtmlRenderScreen.kt                       # 🖼️ SCREEN
│   │       ├── HtmlRenderViewModel.kt
│   │       ├── HtmlRenderState.kt
│   │       ├── organisms/
│   │       │   ├── CodeEditorPanel.kt
│   │       │   ├── HtmlPreviewWebView.kt
│   │       │   ├── RenderSettingsPanel.kt
│   │       │   └── TemplatePicker.kt
│   │       └── molecules/
│   │           ├── CodeHighlighter.kt
│   │           ├── FileImportButton.kt
│   │           ├── PreviewControls.kt
│   │           ├── DebugConsole.kt
│   │           ├── RenderProgressDialog.kt
│   │           ├── RenderResultSheet.kt
│   │           ├── AnimatedTextTemplate.kt
│   │           ├── LowerThirdTemplate.kt
│   │           └── IntroOutroTemplate.kt
│   │
│   └── feature-recap/                                    # 🎬 recap scenes
│       └── src/main/java/com/motion/feature/recap/
│           ├── RecapScreen.kt                            # 🖼️ SCREEN
│           ├── RecapViewModel.kt
│           ├── RecapState.kt
│           ├── organisms/
│           │   ├── SceneListPanel.kt
│           │   ├── SceneTimeline.kt
│           │   ├── SelectionSummary.kt
│           │   ├── RecapStylePicker.kt
│           │   ├── TransitionPicker.kt
│           │   └── MusicPicker.kt
│           └── molecules/
│               ├── SceneCard.kt
│               ├── ScenePreviewSheet.kt
│               ├── AutoSelectButton.kt
│               ├── DurationSlider.kt
│               ├── SceneSelector.kt
│               ├── RecapPreviewPlayer.kt
│               └── RecapExportButton.kt
│
└── docs/
    ├── architecture.md
    ├── design-system.md
    ├── project-format.md
    ├── subtitle-format.md
    ├── effects-catalog.md
    ├── transitions-catalog.md
    ├── recap-workflow.md
    ├── scene-detection.md
    └── roadmap.md