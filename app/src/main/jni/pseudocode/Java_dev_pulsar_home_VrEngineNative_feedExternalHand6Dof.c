// Java_dev_pulsar_home_VrEngineNative_feedExternalHand6Dof @ 0x001461d8

void Java_dev_pulsar_home_VrEngineNative_feedExternalHand6Dof
               (float param_1,float param_2,float param_3,float param_4,undefined4 param_5,
               undefined4 param_6,undefined4 param_7,undefined8 param_8,undefined8 param_9,
               uint param_10,char param_11)

{
  long lVar1;
  long lVar2;
  __time_t _Var3;
  long lVar4;
  long lVar5;
  float fVar6;
  undefined8 uVar7;
  undefined8 uVar8;
  timespec local_70;
  
  if ((param_10 < 2) && (ph::gEngine != 0)) {
    local_70.tv_sec = 0;
    local_70.tv_nsec = 0;
    clock_gettime(1,&local_70);
    lVar5 = local_70.tv_nsec;
    _Var3 = local_70.tv_sec;
    lVar1 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar2 = ph::gEngine;
    lVar4 = 0;
    *(bool *)(ph::gEngine + (ulong)param_10 * 0x30 + 0x3368) = param_11 == '\x01';
    if (param_11 == '\x01') {
      lVar4 = lVar5 + _Var3 * 1000000000;
      fVar6 = SQRT(param_2 * param_2 + param_1 * param_1 + param_3 * param_3 + param_4 * param_4);
      if (1e-07 <= fVar6) {
        fVar6 = 1.0 / fVar6;
        uVar7 = CONCAT44(param_2 * fVar6,param_1 * fVar6);
        uVar8 = CONCAT44(param_4 * fVar6,param_3 * fVar6);
      }
      else {
        uVar8 = 0x3f80000000000000;
        uVar7 = 0;
      }
      lVar5 = lVar2 + (ulong)param_10 * 0x30;
      *(undefined8 *)(lVar5 + 0x3380) = uVar8;
      *(undefined8 *)(lVar5 + 0x3378) = uVar7;
      *(undefined4 *)(lVar5 + 0x3388) = param_5;
      *(undefined4 *)(lVar5 + 0x338c) = param_6;
      *(undefined4 *)(lVar5 + 0x3390) = param_7;
    }
    *(long *)(lVar2 + (ulong)param_10 * 0x30 + 0x3370) = lVar4;
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  return;
}


