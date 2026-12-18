// Java_dev_pulsar_home_VrEngineNative_handleControllerButton @ 0x001459c4

undefined8
Java_dev_pulsar_home_VrEngineNative_handleControllerButton
          (long *param_1,undefined8 param_2,bool param_3)

{
  undefined8 uVar1;
  int local_88;
  int local_80;
  undefined8 local_7c;
  int local_74;
  undefined8 local_70;
  int local_68;
  undefined8 local_64;
  long local_58;
  undefined8 local_50;
  undefined8 uStack_48;
  float local_40;
  undefined4 local_3c;
  undefined4 uStack_38;
  float local_34;
  undefined4 uStack_30;
  undefined4 uStack_2c;
  float fStack_28;
  
  uStack_48 = 0x3f0000003f000000;
  local_50 = 0xbf800000bf800000;
  uStack_38 = 0x3f000000;
  local_40 = -1.0;
  local_3c = 0x3f000000;
  uStack_2c = 0x3f000000;
  fStack_28 = 0.0;
  local_34 = -1.0;
  uStack_30 = 0x3f000000;
  if (ph::gEngine != 0) {
    ph::VrEngine::handleControllerButton((int)ph::gEngine,param_3);
    uStack_48 = local_7c;
    local_40 = (float)local_74;
    local_34 = (float)local_68;
    local_3c = (undefined4)local_70;
    uStack_38 = (undefined4)((ulong)local_70 >> 0x20);
    local_50 = CONCAT44((float)local_80,(float)local_88);
    fStack_28 = (float)local_58;
    uStack_30 = (undefined4)local_64;
    uStack_2c = (undefined4)((ulong)local_64 >> 0x20);
  }
  uVar1 = (**(code **)(*param_1 + 0x5a8))(param_1,0xb);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar1,0,0xb,&local_50);
  return uVar1;
}


