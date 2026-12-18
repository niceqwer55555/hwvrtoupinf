// Java_dev_pulsar_home_VrEngineNative_releaseSurface @ 0x00144cb8

void Java_dev_pulsar_home_VrEngineNative_releaseSurface(void)

{
  if (ph::gEngine == (VrEngine *)0x0) {
    return;
  }
  ph::VrEngine::releaseEgl(ph::gEngine);
  return;
}


