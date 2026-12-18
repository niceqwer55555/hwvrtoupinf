// Java_dev_pulsar_home_VrEngineNative_push6DofImu @ 0x0013a7c8

void Java_dev_pulsar_home_VrEngineNative_push6DofImu
               (undefined8 param_1,undefined4 param_2,undefined4 param_3,uint param_4,
               undefined4 param_5,undefined4 param_6,uint param_7,undefined8 param_8,
               undefined8 param_9,undefined8 param_10)

{
  long lVar1;
  long lVar2;
  char acStack_1c0 [248];
  undefined8 local_c8;
  undefined8 uStack_c0;
  undefined8 local_b8;
  undefined8 *puStack_b0;
  undefined8 local_a8;
  undefined8 local_a0;
  undefined8 uStack_98;
  undefined4 local_90;
  undefined4 uStack_8c;
  ulong local_88;
  
  lVar1 = ph::gEngine;
  if (((ph::gEngine != 0) && (*(char *)(ph::gEngine + 0x1a9) != '\0')) &&
     (lVar2 = *(long *)(ph::gEngine + 0x1e8), lVar2 != 0)) {
    *(undefined8 *)(ph::gEngine + 0x2a38) = param_10;
    local_a8 = 0;
    local_a0 = 0;
    _local_90 = CONCAT44(param_3,param_2);
    local_88 = (ulong)param_4;
    puStack_b0 = (undefined8 *)0x0;
    local_b8 = 0;
    uStack_c0 = 0;
    local_c8 = 0;
    uStack_98 = param_1;
    strncpy(acStack_1c0,"fmt:imu",0xff);
    uStack_c0 = 0x20;
    local_b8 = param_10;
    puStack_b0 = &local_a0;
    (**(code **)(*(long *)(lVar1 + 0x1d8) + 0x70))(lVar2,acStack_1c0);
    local_a8 = 0;
    local_a0 = 1;
    _local_90 = CONCAT44(param_6,param_5);
    local_88 = (ulong)param_7;
    puStack_b0 = (undefined8 *)0x0;
    local_b8 = 0;
    uStack_c0 = 0;
    local_c8 = 0;
    uStack_98 = param_1;
    strncpy(acStack_1c0,"fmt:imu",0xff);
    uStack_c0 = 0x20;
    local_b8 = param_10;
    puStack_b0 = &local_a0;
    (**(code **)(*(long *)(lVar1 + 0x1d8) + 0x70))(*(undefined8 *)(lVar1 + 0x1e8),acStack_1c0);
  }
  return;
}


