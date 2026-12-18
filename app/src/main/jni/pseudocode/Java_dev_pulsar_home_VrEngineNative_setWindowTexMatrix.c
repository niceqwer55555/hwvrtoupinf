// Java_dev_pulsar_home_VrEngineNative_setWindowTexMatrix @ 0x00144cf4

void Java_dev_pulsar_home_VrEngineNative_setWindowTexMatrix
               (long *param_1,undefined8 param_2,uint param_3,long param_4,char param_5)

{
  long lVar1;
  int iVar2;
  
  lVar1 = ph::gEngine;
  if ((4 < param_3) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
                    /* try { // try from 00144d48 to 00144d8b has its CatchHandler @ 00144de0 */
  if ((param_4 != 0) && (iVar2 = (**(code **)(*param_1 + 0x558))(param_1,param_4), 0xf < iVar2)) {
    (**(code **)(*param_1 + 0x668))
              (param_1,param_4,0,0x10,ph::gEngine + (ulong)param_3 * 0x40 + 0x3190);
  }
  *(bool *)(ph::gEngine + (ulong)param_3 * 0x78 + 0x2f39) = param_5 == '\x01';
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


