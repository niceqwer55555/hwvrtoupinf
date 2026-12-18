// Java_dev_pulsar_home_VrEngineNative_feedExternalHead6Dof @ 0x0014604c

void Java_dev_pulsar_home_VrEngineNative_feedExternalHead6Dof
               (float param_1,float param_2,float param_3,float param_4,undefined4 param_5,
               undefined4 param_6,undefined4 param_7,undefined8 param_8,undefined8 param_9,
               undefined8 param_10)

{
  char cVar1;
  long lVar2;
  long lVar3;
  __time_t _Var4;
  long lVar5;
  float fVar6;
  timespec local_90;
  
  if (ph::gEngine != 0) {
    local_90.tv_sec = 0;
    local_90.tv_nsec = 0;
    clock_gettime(1,&local_90);
    lVar5 = local_90.tv_nsec;
    _Var4 = local_90.tv_sec;
    lVar2 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    lVar3 = ph::gEngine;
    fVar6 = SQRT(param_2 * param_2 + param_1 * param_1 + param_3 * param_3 + param_4 * param_4);
    if (1e-07 <= fVar6) {
      fVar6 = 1.0 / fVar6;
      param_1 = fVar6 * param_1;
      param_2 = fVar6 * param_2;
      param_3 = fVar6 * param_3;
      fVar6 = fVar6 * param_4;
    }
    else {
      param_1 = 0.0;
      param_2 = 0.0;
      param_3 = 0.0;
      fVar6 = 1.0;
    }
    cVar1 = *(char *)(ph::gEngine + 0x3310);
    *(float *)(ph::gEngine + 0x3330) = param_1;
    *(float *)(lVar3 + 0x3334) = param_2;
    *(float *)(lVar3 + 0x3338) = param_3;
    *(float *)(lVar3 + 0x333c) = fVar6;
    if (cVar1 == '\0') {
      *(undefined1 *)(lVar3 + 0x3310) = 1;
      *(float *)(lVar3 + 0x3358) = fVar6;
      *(undefined4 *)(lVar3 + 0x335c) = param_5;
      *(float *)(lVar3 + 0x334c) = -param_1;
      *(float *)(lVar3 + 0x3350) = -param_2;
      *(float *)(lVar3 + 0x3354) = -param_3;
      *(undefined4 *)(lVar3 + 0x3360) = param_6;
      *(undefined4 *)(lVar3 + 0x3364) = param_7;
      *(int *)(lVar3 + 0x332c) = *(int *)(lVar3 + 0x332c) + 1;
    }
    *(undefined4 *)(lVar3 + 0x3340) = param_5;
    *(undefined4 *)(lVar3 + 0x3344) = param_6;
    *(undefined4 *)(lVar3 + 0x3348) = param_7;
    *(undefined8 *)(lVar3 + 0x3320) = param_10;
    *(long *)(lVar3 + 0x3318) = lVar5 + _Var4 * 1000000000;
    *(int *)(lVar3 + 0x3328) = *(int *)(lVar3 + 0x3328) + 1;
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
  }
  return;
}


