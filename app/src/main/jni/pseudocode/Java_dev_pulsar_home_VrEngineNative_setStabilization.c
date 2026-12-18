// Java_dev_pulsar_home_VrEngineNative_setStabilization @ 0x0013997c

void Java_dev_pulsar_home_VrEngineNative_setStabilization
               (undefined8 param_1,undefined8 param_2,char param_3)

{
  long lVar1;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
  *(bool *)(lVar1 + 0x149) = param_3 == '\x01';
  *(undefined1 *)(lVar1 + 0x148) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0xc0));
  return;
}


