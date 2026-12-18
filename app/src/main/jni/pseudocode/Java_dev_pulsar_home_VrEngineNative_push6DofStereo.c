// Java_dev_pulsar_home_VrEngineNative_push6DofStereo @ 0x001478d8

uint Java_dev_pulsar_home_VrEngineNative_push6DofStereo
               (long *param_1,undefined8 param_2,ulong param_3,uint param_4,long param_5,
               long param_6)

{
  uint uVar1;
  uchar *puVar2;
  uchar *puVar3;
  uint uVar4;
  
  if (param_6 == 0) {
    return 0;
  }
  if (param_5 == 0) {
    return 0;
  }
  if (ph::gEngine == 0) {
    return 0;
  }
  puVar2 = (uchar *)(**(code **)(*param_1 + 0x5c0))(param_1,param_5,0);
  puVar3 = (uchar *)(**(code **)(*param_1 + 0x5c0))(param_1,param_6,0);
  if ((puVar2 == (uchar *)0x0) || (puVar3 == (uchar *)0x0)) {
    uVar4 = 0;
    uVar1 = 0;
    if (puVar2 == (uchar *)0x0) goto LAB_001479ac;
  }
  else {
    uVar1 = ph::Pulsar6DofRuntime::pushStereoAFrame
                      ((Pulsar6DofRuntime *)(ph::gEngine + 0x668),param_3,param_4,puVar2,puVar3);
  }
  uVar4 = uVar1;
  (**(code **)(*param_1 + 0x600))(param_1,param_5,puVar2,2);
LAB_001479ac:
  if (puVar3 != (uchar *)0x0) {
    (**(code **)(*param_1 + 0x600))(param_1,param_6,puVar3,2);
  }
  return uVar4 & 1;
}


