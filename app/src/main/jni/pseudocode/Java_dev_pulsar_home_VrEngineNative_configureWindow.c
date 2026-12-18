// Java_dev_pulsar_home_VrEngineNative_configureWindow @ 0x00144df4

void Java_dev_pulsar_home_VrEngineNative_configureWindow
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined4 param_5,undefined4 param_6,undefined8 param_7,undefined8 param_8,
               uint param_9,char param_10,undefined4 param_11,char param_12,char param_13)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((param_9 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar2 = ph::gEngine + (ulong)param_9 * 0x78;
    *(undefined4 *)(lVar2 + 0x2f48) = param_1;
    *(bool *)(lVar2 + 0x2f38) = param_10 == '\x01';
    *(undefined4 *)(lVar2 + 0x2f4c) = param_2;
    *(undefined4 *)(lVar2 + 0x2f50) = param_3;
    *(undefined4 *)(lVar2 + 0x2f54) = param_4;
    *(undefined4 *)(lVar2 + 0x2f58) = param_5;
    *(undefined4 *)(lVar2 + 0x2f5c) = param_6;
    *(undefined4 *)(lVar2 + 0x2f88) = param_11;
    *(bool *)(lVar2 + 0x2f8c) = param_12 == '\x01';
    *(bool *)(lVar2 + 0x2f60) = param_13 == '\x01';
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
    return;
  }
  return;
}


