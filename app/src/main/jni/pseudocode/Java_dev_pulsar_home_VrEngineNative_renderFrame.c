// Java_dev_pulsar_home_VrEngineNative_renderFrame @ 0x0013a484

void Java_dev_pulsar_home_VrEngineNative_renderFrame(float param_1)

{
  if (ph::gEngine == (VrEngine *)0x0) {
    return;
  }
  ph::VrEngine::renderFrame(ph::gEngine,param_1);
  return;
}


