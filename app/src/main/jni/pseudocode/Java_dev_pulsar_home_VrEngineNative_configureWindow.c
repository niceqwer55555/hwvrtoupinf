// Java_dev_pulsar_home_VrEngineNative_configureWindow @ 0x001396c4

void Java_dev_pulsar_home_VrEngineNative_configureWindow
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined4 param_5,undefined4 param_6,undefined8 param_7,undefined8 param_8,
               uint param_9,char param_10,undefined4 param_11,char param_12,char param_13)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((param_9 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
    lVar2 = ph::gEngine + (ulong)param_9 * 0x5c;
    *(undefined4 *)(lVar2 + 0x2a80) = param_1;
    *(bool *)(lVar2 + 0x2a78) = param_10 == '\x01';
    *(undefined4 *)(lVar2 + 0x2a84) = param_2;
    *(undefined4 *)(lVar2 + 0x2a88) = param_3;
    *(undefined4 *)(lVar2 + 0x2a8c) = param_4;
    *(undefined4 *)(lVar2 + 0x2a90) = param_5;
    *(undefined4 *)(lVar2 + 0x2a94) = param_6;
    *(undefined4 *)(lVar2 + 0x2ab0) = param_11;
    *(bool *)(lVar2 + 0x2ab4) = param_12 == '\x01';
    *(bool *)(lVar2 + 0x2a98) = param_13 == '\x01';
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
    return;
  }
  return;
}


