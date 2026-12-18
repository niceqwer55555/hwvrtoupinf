// Java_dev_pulsar_home_VrEngineNative_setSharpness @ 0x00145048

void Java_dev_pulsar_home_VrEngineNative_setSharpness(float param_1)

{
  long lVar1;
  float fVar2;
  float fVar3;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  fVar2 = 0.0;
  if (0.0 <= param_1) {
    fVar2 = param_1;
  }
  fVar3 = 1.0;
  if (fVar2 <= 1.0) {
    fVar3 = fVar2;
  }
  *(float *)(ph::gEngine + 0x578) = fVar3;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


