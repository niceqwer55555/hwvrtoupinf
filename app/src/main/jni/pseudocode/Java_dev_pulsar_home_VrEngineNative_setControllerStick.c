// Java_dev_pulsar_home_VrEngineNative_setControllerStick @ 0x00145fd0

void Java_dev_pulsar_home_VrEngineNative_setControllerStick
               (undefined4 param_1,undefined4 param_2,undefined8 param_3,undefined8 param_4,
               uint param_5)

{
  long lVar1;
  long lVar2;
  
  lVar2 = ph::gEngine;
  if ((param_5 < 2) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar1 = ph::gEngine + (ulong)param_5 * 4;
    *(undefined4 *)(lVar1 + 0x3cc0) = param_1;
    *(undefined4 *)(lVar1 + 0x3cc8) = param_2;
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
    return;
  }
  return;
}


