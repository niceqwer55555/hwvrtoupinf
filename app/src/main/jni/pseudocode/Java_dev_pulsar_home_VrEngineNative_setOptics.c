// Java_dev_pulsar_home_VrEngineNative_setOptics @ 0x001450c4

void Java_dev_pulsar_home_VrEngineNative_setOptics
               (float param_1,undefined4 param_2,undefined4 param_3,undefined8 param_4,
               undefined8 param_5,char param_6,char param_7)

{
  long lVar1;
  long lVar2;
  float fVar3;
  float fVar4;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(undefined4 *)(ph::gEngine + 0x574) = param_3;
  fVar3 = 55.0;
  if (55.0 <= param_1) {
    fVar3 = param_1;
  }
  fVar4 = 80.0;
  if (fVar3 <= 80.0) {
    fVar4 = fVar3;
  }
  *(bool *)(lVar2 + 0x57c) = param_6 == '\x01';
  *(bool *)(lVar2 + 0x57d) = param_7 == '\x01';
  *(float *)(lVar2 + 0x568) = fVar4 * 0.001;
  *(float *)(lVar2 + 0x570) = (fVar4 + -64.0) * 0.0045;
  *(undefined4 *)(lVar2 + 0x32d0) = param_2;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


