// Java_dev_pulsar_home_VrEngineNative_feedImu @ 0x001464c8

void Java_dev_pulsar_home_VrEngineNative_feedImu
               (undefined4 param_1,undefined4 param_2,undefined4 param_3,undefined4 param_4,
               undefined4 param_5,undefined4 param_6,undefined8 param_7,undefined8 param_8,
               long param_9)

{
  undefined4 local_28;
  undefined4 uStack_24;
  undefined4 local_20;
  undefined4 local_1c;
  undefined4 uStack_18;
  undefined4 local_14;
  
  if (ph::gEngine != 0) {
    local_28 = param_4;
    uStack_24 = param_5;
    local_20 = param_6;
    local_1c = param_1;
    uStack_18 = param_2;
    local_14 = param_3;
    ph::ImuFusion::update
              ((ImuFusion *)(ph::gEngine + 0x580),param_9,(Vec3 *)&local_1c,(Vec3 *)&local_28);
  }
  return;
}


