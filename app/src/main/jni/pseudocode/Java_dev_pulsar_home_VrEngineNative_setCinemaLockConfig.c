// Java_dev_pulsar_home_VrEngineNative_setCinemaLockConfig @ 0x00145218

void Java_dev_pulsar_home_VrEngineNative_setCinemaLockConfig
               (float param_1,undefined1 param_2 [16],undefined4 param_3,undefined4 param_4,
               undefined8 param_5,undefined8 param_6,uint param_7,char param_8)

{
  VrEngine *pVVar1;
  undefined8 *puVar2;
  VrEngine *pVVar3;
  VrEngine *pVVar4;
  uint uVar5;
  float fVar6;
  float fVar7;
  undefined8 local_e0;
  undefined8 uStack_d8;
  timespec local_d0 [7];
  undefined4 local_60;
  undefined4 uStack_5c;
  undefined4 uStack_58;
  undefined4 uStack_54;
  
  pVVar1 = ph::gEngine;
  if (ph::gEngine != (VrEngine *)0x0) {
    uVar5 = param_7;
    if (1 < (int)param_7) {
      uVar5 = 2;
    }
    uVar5 = uVar5 & ((int)uVar5 >> 0x1f ^ 0xffffffffU);
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
    uStack_5c = 0x3a83126f;
    fVar6 = 0.0;
    if (0.0 <= param_1) {
      fVar6 = param_1;
    }
    fVar7 = 35.0;
    if (fVar6 <= 35.0) {
      fVar7 = fVar6;
    }
    *(float *)(pVVar1 + 0x634) = fVar7 * 0.001;
    std::__ndk1::mutex::unlock((mutex *)(pVVar1 + 0x580));
    pVVar1 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
    pVVar1[0x60a] = (VrEngine)(param_8 == '\x01' || param_7 == 1);
    std::__ndk1::mutex::unlock((mutex *)(pVVar1 + 0x580));
    local_60 = ph::ImuFusion::sampleForRender(0.0);
    local_d0[0].tv_sec = 0;
    local_d0[0].tv_nsec = 0;
    uStack_58 = param_3;
    uStack_54 = param_4;
    clock_gettime(1,local_d0);
    pVVar3 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
    pVVar4 = ph::gEngine;
    pVVar1 = ph::gEngine + 0x3e9c;
    ph::gEngine[0x3ea0] = (VrEngine)(param_8 == '\x01');
    if (*(uint *)pVVar1 != uVar5) {
                    /* try { // try from 00145334 to 00145343 has its CatchHandler @ 0014539c */
      ph::ExternalPoseState::sample((long)(pVVar4 + 0x3310));
      puVar2 = (undefined8 *)&local_60;
      if ((char)local_d0[0].tv_sec != '\0') {
        puVar2 = (undefined8 *)((ulong)local_d0 | 4);
      }
      uStack_d8 = puVar2[1];
      local_e0 = *puVar2;
                    /* try { // try from 00145364 to 0014536f has its CatchHandler @ 00145398 */
      ph::VrEngine::switchCinemaLockModeLocked(ph::gEngine,uVar5,(Quat *)&local_e0);
    }
    std::__ndk1::mutex::unlock((mutex *)(pVVar3 + 0x2f10));
  }
  return;
}


