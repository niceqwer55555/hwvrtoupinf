// Java_dev_pulsar_home_VrEngineNative_setControllerModelTransform @ 0x0014701c

void Java_dev_pulsar_home_VrEngineNative_setControllerModelTransform
               (float param_1,float param_2,float param_3,float param_4,float param_5,
               undefined4 param_6,undefined4 param_7,undefined4 param_8,undefined8 param_9,
               undefined8 param_10,uint param_11,char param_12)

{
  long lVar1;
  long lVar2;
  undefined8 uVar3;
  undefined8 uVar4;
  float fVar5;
  undefined8 uVar6;
  undefined8 uVar7;
  float in_stack_00000000;
  float in_stack_00000008;
  float in_stack_00000010;
  float in_stack_00000018;
  
  lVar2 = ph::gEngine;
  if ((1 < param_11) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar1 = ph::gEngine + (ulong)param_11 * 0x40;
  *(bool *)(lVar1 + 0x440) = 0.0 < param_1 && param_12 == '\x01';
  *(float *)(lVar1 + 0x444) = param_1;
  fVar5 = SQRT(param_3 * param_3 + param_2 * param_2 + param_4 * param_4 + param_5 * param_5);
  uVar4 = 0x3f80000000000000;
  uVar3 = 0;
  uVar6 = uVar3;
  uVar7 = uVar4;
  if (1e-07 <= fVar5) {
    fVar5 = 1.0 / fVar5;
    uVar6 = CONCAT44(param_3 * fVar5,param_2 * fVar5);
    uVar7 = CONCAT44(param_5 * fVar5,param_4 * fVar5);
  }
  *(undefined4 *)(lVar1 + 0x458) = param_6;
  *(undefined8 *)(lVar1 + 0x450) = uVar7;
  *(undefined8 *)(lVar1 + 0x448) = uVar6;
  *(undefined4 *)(lVar1 + 0x45c) = param_7;
  *(undefined4 *)(lVar1 + 0x460) = param_8;
  fVar5 = SQRT(in_stack_00000008 * in_stack_00000008 + in_stack_00000000 * in_stack_00000000 +
               in_stack_00000010 * in_stack_00000010 + in_stack_00000018 * in_stack_00000018);
  if (1e-07 <= fVar5) {
    fVar5 = 1.0 / fVar5;
    uVar3 = CONCAT44(in_stack_00000008 * fVar5,in_stack_00000000 * fVar5);
    uVar4 = CONCAT44(in_stack_00000018 * fVar5,in_stack_00000010 * fVar5);
  }
  *(undefined8 *)(lVar1 + 0x46c) = uVar4;
  *(undefined8 *)(lVar1 + 0x464) = uVar3;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
  return;
}


