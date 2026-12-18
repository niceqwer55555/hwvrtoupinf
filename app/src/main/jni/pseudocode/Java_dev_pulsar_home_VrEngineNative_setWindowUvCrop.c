// Java_dev_pulsar_home_VrEngineNative_setWindowUvCrop @ 0x00144f10

void Java_dev_pulsar_home_VrEngineNative_setWindowUvCrop
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined8 param_5,undefined8 param_6,uint param_7)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((param_7 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar2 = ph::gEngine + (ulong)param_7 * 0x78;
    *(undefined4 *)(lVar2 + 0x2f90) = param_1;
    *(undefined4 *)(lVar2 + 0x2f94) = param_2;
    *(undefined4 *)(lVar2 + 0x2f98) = param_3;
    *(undefined4 *)(lVar2 + 0x2f9c) = param_4;
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
    return;
  }
  return;
}


