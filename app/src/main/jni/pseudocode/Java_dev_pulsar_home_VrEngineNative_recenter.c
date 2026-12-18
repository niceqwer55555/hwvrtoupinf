// Java_dev_pulsar_home_VrEngineNative_recenter @ 0x0013a304

void Java_dev_pulsar_home_VrEngineNative_recenter(void)

{
  undefined8 *puVar1;
  char *pcVar2;
  long lVar3;
  long lVar4;
  float fVar5;
  float fVar6;
  float fVar7;
  float fVar8;
  float fVar9;
  float fVar10;
  float local_38;
  float fStack_34;
  
  lVar3 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
  fVar7 = *(float *)(lVar3 + 0xec);
  fVar6 = *(float *)(lVar3 + 0xf0);
  fVar9 = *(float *)(lVar3 + 0xe8);
  fVar10 = fVar9 + fVar6 * 0.0;
  fVar8 = fVar6 * -0.0 - fVar7;
  fVar5 = fVar7 * -0.0 + fVar9 * 0.0;
  fVar10 = fVar10 + fVar10;
  fVar8 = fVar8 + fVar8;
  fVar5 = fVar5 + fVar5;
  fVar5 = atan2f(-(-(fVar6 * fVar10) + fVar5 * fVar7 + *(float *)(lVar3 + 0xf4) * fVar8 + 0.0),
                 -(*(float *)(lVar3 + 0xf4) * fVar5 + -1.0 + -(fVar7 * fVar8) + fVar10 * fVar9));
  sincosf(fVar5 * -0.5,&fStack_34,&local_38);
  *(undefined1 *)(lVar3 + 0x148) = 0;
  *(float *)(lVar3 + 0x104) = local_38;
  *(float *)(lVar3 + 0xf8) = fStack_34 * 0.0;
  *(float *)(lVar3 + 0xfc) = fStack_34;
  *(float *)(lVar3 + 0x100) = fStack_34 * 0.0;
  std::__ndk1::mutex::unlock((mutex *)(lVar3 + 0xc0));
  lVar3 = ph::gEngine;
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x29d4));
  *(undefined1 *)(lVar3 + 0x2a34) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar3 + 0x29d4));
  lVar3 = ph::gEngine;
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar4 = ph::gEngine;
  pcVar2 = (char *)(ph::gEngine + 0x2dc0);
  puVar1 = (undefined8 *)(ph::gEngine + 0x2e60);
  *(undefined8 *)(ph::gEngine + 0x2e68) = 0;
  *puVar1 = 0;
  if (*pcVar2 != '\0') {
    *(undefined8 *)(lVar4 + 0x2df4) = *(undefined8 *)(lVar4 + 0x2dd8);
    *(undefined4 *)(lVar4 + 0x2df0) = *(undefined4 *)(lVar4 + 0x2dd4);
    *(ulong *)(lVar4 + 0x2de4) =
         CONCAT44(-(float)((ulong)*(undefined8 *)(lVar4 + 0x2dc8) >> 0x20),
                  -(float)*(undefined8 *)(lVar4 + 0x2dc8));
    *(float *)(lVar4 + 0x2dec) = -*(float *)(lVar4 + 0x2dd0);
    *(undefined4 *)(lVar4 + 0x2dfc) = *(undefined4 *)(lVar4 + 0x2de0);
  }
  std::__ndk1::mutex::unlock((mutex *)(lVar3 + 0x2a50));
  return;
}


