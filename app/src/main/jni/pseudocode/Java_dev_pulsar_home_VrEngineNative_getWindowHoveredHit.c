// Java_dev_pulsar_home_VrEngineNative_getWindowHoveredHit @ 0x00146a18

undefined8
Java_dev_pulsar_home_VrEngineNative_getWindowHoveredHit
          (long *param_1,undefined8 param_2,uint param_3)

{
  long lVar1;
  undefined8 uVar2;
  long lVar3;
  undefined4 uVar4;
  undefined8 local_50;
  undefined4 local_48;
  
  lVar1 = ph::gEngine;
  local_48 = 0x3f000000;
  local_50 = 0x3f00000000000000;
  if ((param_3 < 5) && (ph::gEngine != 0)) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar3 = ph::gEngine + (ulong)param_3 * 0x78;
    uVar4 = 0;
    if (*(char *)(lVar3 + 0x2fa0) != '\0') {
      uVar4 = 0x3f800000;
    }
    local_50 = CONCAT44(*(undefined4 *)(lVar3 + 0x2fa8),uVar4);
    local_48 = *(undefined4 *)(lVar3 + 0x2fac);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  uVar2 = (**(code **)(*param_1 + 0x5a8))(param_1,3);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar2,0,3,&local_50);
  return uVar2;
}


