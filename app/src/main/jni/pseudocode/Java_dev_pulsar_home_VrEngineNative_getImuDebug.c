// Java_dev_pulsar_home_VrEngineNative_getImuDebug @ 0x001465dc

undefined8 Java_dev_pulsar_home_VrEngineNative_getImuDebug(long *param_1)

{
  long lVar1;
  undefined8 uVar2;
  undefined8 local_70;
  float fStack_68;
  undefined4 uStack_64;
  undefined4 local_60;
  undefined4 uStack_5c;
  undefined4 uStack_58;
  undefined4 uStack_54;
  undefined4 uStack_50;
  undefined4 local_4c;
  undefined8 local_48;
  float local_40;
  
  lVar1 = ph::gEngine;
  local_40 = 0.0;
  uStack_58 = 0;
  uStack_54 = 0;
  local_60 = 0;
  uStack_5c = 0;
  local_48 = 0;
  uStack_50 = 0;
  local_4c = 0;
  fStack_68 = 0.0;
  uStack_64 = 0;
  local_70 = 0;
  if (ph::gEngine != 0) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
    local_70 = NEON_scvtf(*(undefined8 *)(ph::gEngine + 0x638),4);
    fStack_68 = (float)*(int *)(ph::gEngine + 0x640);
    local_4c = *(undefined4 *)(ph::gEngine + 0x65c);
    uStack_5c = (undefined4)*(undefined8 *)(ph::gEngine + 0x64c);
    uStack_58 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x64c) >> 0x20);
    uStack_64 = (undefined4)*(undefined8 *)(ph::gEngine + 0x644);
    local_60 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x644) >> 0x20);
    uStack_54 = (undefined4)*(undefined8 *)(ph::gEngine + 0x654);
    uStack_50 = (undefined4)((ulong)*(undefined8 *)(ph::gEngine + 0x654) >> 0x20);
    local_48 = CONCAT44((float)((ulong)*(undefined8 *)(ph::gEngine + 0x5d4) >> 0x20) / 0.017453292,
                        (float)*(undefined8 *)(ph::gEngine + 0x5d4) / 0.017453292);
    local_40 = *(float *)(ph::gEngine + 0x5dc) / 0.017453292;
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x580));
  }
  uVar2 = (**(code **)(*param_1 + 0x5a8))(param_1,0xd);
  (**(code **)(*param_1 + 0x6a8))(param_1,uVar2,0,0xd,&local_70);
  return uVar2;
}


