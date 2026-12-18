// Java_dev_pulsar_home_VrEngineNative_setControllerModelPreview @ 0x00146fb4

void Java_dev_pulsar_home_VrEngineNative_setControllerModelPreview
               (undefined8 param_1,undefined8 param_2,char param_3)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x4c0) = param_3 == '\x01';
  *(undefined1 *)(lVar2 + 0x4c1) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


