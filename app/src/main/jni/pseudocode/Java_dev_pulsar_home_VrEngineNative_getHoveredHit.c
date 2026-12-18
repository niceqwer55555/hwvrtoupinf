// Java_dev_pulsar_home_VrEngineNative_getHoveredHit @ 0x00146960

undefined8 Java_dev_pulsar_home_VrEngineNative_getHoveredHit(long *param_1)

{
  long lVar1;
  undefined8 uVar2;
  float local_40;
  undefined4 uStack_3c;
  undefined4 local_38;
  
  lVar1 = ph::gEngine;
  local_38 = 0x3f000000;
  local_40 = -1.0;
  uStack_3c = 0x3f000000;
  if (ph::gEngine != 0) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    local_40 = (float)*(int *)(ph::gEngine + 0x3bf4);
    uStack_3c = (undefined4)*(undefined8 *)(ph::gEngine + 0x3bf8);
    local_38 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x3bf8) >> 0x20);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  uVar2 = (**(code **)(*param_1 + 0x5a8))(param_1,3);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar2,0,3,&local_40);
  return uVar2;
}


