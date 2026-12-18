// Java_dev_pulsar_home_VrEngineNative_setWindowTexSize @ 0x00144fac

void Java_dev_pulsar_home_VrEngineNative_setWindowTexSize
               (undefined8 param_1,undefined8 param_2,uint param_3,int param_4,int param_5)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if ((4 < param_3) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  if (0 < param_4) {
    *(int *)(ph::gEngine + (ulong)param_3 * 0x78 + 0x2f40) = param_4;
  }
  if (0 < param_5) {
    *(int *)(lVar2 + (ulong)param_3 * 0x78 + 0x2f44) = param_5;
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


