// Java_dev_pulsar_home_VrEngineNative_feedExternalHand6Dof @ 0x00139edc

void Java_dev_pulsar_home_VrEngineNative_feedExternalHand6Dof
               (float param_1,float param_2,float param_3,float param_4,undefined4 param_5,
               undefined4 param_6,undefined4 param_7,undefined8 param_8,undefined8 param_9,
               uint param_10,char param_11)

{
  long lVar1;
  long lVar2;
  float fVar3;
  undefined8 uVar4;
  undefined8 uVar5;
  
  lVar1 = ph::gEngine;
  if ((1 < param_10) || (ph::gEngine == 0)) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + (ulong)param_10 * 0x24 + 0x2e00) = param_11 == '\x01';
  if (param_11 == '\x01') {
    fVar3 = SQRT(param_2 * param_2 + param_1 * param_1 + param_3 * param_3 + param_4 * param_4);
    if (1e-07 <= fVar3) {
      fVar3 = 1.0 / fVar3;
      uVar4 = CONCAT44(param_2 * fVar3,param_1 * fVar3);
      uVar5 = CONCAT44(param_4 * fVar3,param_3 * fVar3);
    }
    else {
      uVar5 = 0x3f80000000000000;
      uVar4 = 0;
    }
    lVar2 = lVar2 + (ulong)param_10 * 0x24;
    *(undefined8 *)(lVar2 + 0x2e10) = uVar5;
    *(undefined8 *)(lVar2 + 0x2e08) = uVar4;
    *(undefined4 *)(lVar2 + 0x2e18) = param_5;
    *(undefined4 *)(lVar2 + 0x2e1c) = param_6;
    *(undefined4 *)(lVar2 + 0x2e20) = param_7;
    *(undefined4 *)(lVar2 + 0x2e04) = 0;
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}


