// Java_dev_pulsar_home_VrEngineNative_recenter @ 0x001466d0

void Java_dev_pulsar_home_VrEngineNative_recenter(void)

{
  undefined8 *puVar1;
  long lVar2;
  long lVar3;
  float fVar4;
  float fVar5;
  float fVar6;
  float fVar7;
  float fVar8;
  float fVar9;
  float local_38;
  float fStack_34;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
  fVar5 = *(float *)(lVar2 + 0x5b0);
  fVar6 = *(float *)(lVar2 + 0x5ac);
  fVar8 = *(float *)(lVar2 + 0x5a8);
  fVar9 = fVar8 + fVar5 * 0.0;
  fVar7 = fVar5 * -0.0 - fVar6;
  fVar4 = fVar6 * -0.0 + fVar8 * 0.0;
  fVar9 = fVar9 + fVar9;
  fVar7 = fVar7 + fVar7;
  fVar4 = fVar4 + fVar4;
  fVar4 = atan2f(-(-(fVar5 * fVar9) + fVar4 * fVar6 + *(float *)(lVar2 + 0x5b4) * fVar7 + 0.0),
                 -(*(float *)(lVar2 + 0x5b4) * fVar4 + -1.0 + -(fVar6 * fVar7) + fVar9 * fVar8));
  sincosf(fVar4 * -0.5,&fStack_34,&local_38);
  *(undefined1 *)(lVar2 + 0x608) = 0;
  *(float *)(lVar2 + 0x5bc) = fStack_34;
  *(float *)(lVar2 + 0x5c4) = local_38;
  *(float *)(lVar2 + 0x5b8) = fStack_34 * 0.0;
  *(float *)(lVar2 + 0x5c0) = fStack_34 * 0.0;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x580));
  lVar2 = ph::gEngine;
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2e94));
  *(undefined1 *)(lVar2 + 0x2ef4) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2e94));
  lVar2 = ph::gEngine;
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar3 = ph::gEngine;
  puVar1 = (undefined8 *)(ph::gEngine + 0x3ea4);
  *(undefined8 *)(ph::gEngine + 0x3c48) = 0;
  *puVar1 = 0;
  *(undefined8 *)(lVar3 + 0x3eac) = 0;
  *(undefined8 *)(lVar3 + 0x3c00) = 0xffffffffffffffff;
  *(undefined8 *)(lVar3 + 0x3eb4) = 0;
  *(undefined8 *)(lVar3 + 0x3ebc) = 0x3f80000000000000;
  *(undefined2 *)(lVar3 + 0x3c08) = 0;
  *(undefined2 *)(lVar3 + 0x3c38) = 0;
  *(undefined8 *)(lVar3 + 0x3c40) = 0x3f0000003f000000;
  *(undefined8 *)(lVar3 + 0x3c58) = 0x3f0000003f000000;
  *(undefined1 *)(lVar3 + 0x3c3a) = 0;
  *(undefined8 *)(lVar3 + 0x3c74) = 0;
  *(undefined8 *)(lVar3 + 0x3c6c) = 0x3f0000003f000000;
  *(undefined8 *)(lVar3 + 0x3c8c) = 0;
  *(undefined8 *)(lVar3 + 0x3c84) = 0x3f0000003f000000;
  *(undefined8 *)(lVar3 + 0x3c7c) = 0xffffffff00000000;
  *(undefined4 *)(lVar3 + 0x3c4f) = 0;
  *(undefined2 *)(lVar3 + 0x3d00) = 0;
  *(undefined8 *)(lVar3 + 0x3e94) = 0;
  *(undefined1 *)(lVar3 + 0x3d18) = 0;
  *(undefined1 *)(lVar3 + 0x3c0a) = 0;
  *(undefined4 *)(lVar3 + 0x3c0c) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x3c3c) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x3c54) = 0xffffffff;
  *(undefined8 *)(lVar3 + 0x3c60) = 0;
  *(undefined4 *)(lVar3 + 0x3c68) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x3c94) = 0;
  *(undefined4 *)(lVar3 + 0x2f6c) = 0;
  *(undefined8 *)(lVar3 + 0x2f70) = 0;
  *(undefined2 *)(lVar3 + 0x2fa1) = 0;
  *(undefined4 *)(lVar3 + 0x2fa4) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x2fe4) = 0;
  *(undefined8 *)(lVar3 + 0x2fe8) = 0;
  *(undefined2 *)(lVar3 + 0x3019) = 0;
  *(undefined4 *)(lVar3 + 0x301c) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x305c) = 0;
  *(undefined8 *)(lVar3 + 0x3060) = 0;
  *(undefined2 *)(lVar3 + 0x3091) = 0;
  *(undefined4 *)(lVar3 + 0x3094) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x30d4) = 0;
  *(undefined8 *)(lVar3 + 0x30d8) = 0;
  *(undefined2 *)(lVar3 + 0x3109) = 0;
  *(undefined4 *)(lVar3 + 0x310c) = 0xffffffff;
  *(undefined4 *)(lVar3 + 0x314c) = 0;
  *(undefined8 *)(lVar3 + 0x3150) = 0;
  *(undefined2 *)(lVar3 + 0x3181) = 0;
  *(undefined4 *)(lVar3 + 0x3184) = 0xffffffff;
  if (*(char *)(lVar3 + 0x3310) != '\0') {
    *(undefined8 *)(lVar3 + 0x335c) = *(undefined8 *)(lVar3 + 0x3340);
    *(undefined4 *)(lVar3 + 0x3364) = *(undefined4 *)(lVar3 + 0x3348);
    *(undefined4 *)(lVar3 + 0x3358) = *(undefined4 *)(lVar3 + 0x333c);
    *(ulong *)(lVar3 + 0x334c) =
         CONCAT44(-(float)((ulong)*(undefined8 *)(lVar3 + 0x3330) >> 0x20),
                  -(float)*(undefined8 *)(lVar3 + 0x3330));
    *(float *)(lVar3 + 0x3354) = -*(float *)(lVar3 + 0x3338);
    *(int *)(lVar3 + 0x332c) = *(int *)(lVar3 + 0x332c) + 1;
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2f10));
  return;
}


