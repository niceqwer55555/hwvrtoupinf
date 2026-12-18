// Java_dev_pulsar_home_VrEngineNative_setCinemaLockConfig @ 0x001399cc

void Java_dev_pulsar_home_VrEngineNative_setCinemaLockConfig
               (float param_1,undefined8 param_2,undefined8 param_3,uint param_4,char param_5)

{
  uint uVar1;
  long lVar2;
  long lVar3;
  uint uVar4;
  float fVar5;
  float fVar6;
  float fVar7;
  float fVar8;
  float fVar9;
  float fVar10;
  float local_48;
  float local_44;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine != 0) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
    lVar3 = ph::gEngine;
    uVar4 = param_4;
    if (1 < (int)param_4) {
      uVar4 = 2;
    }
    uVar4 = uVar4 & ((int)uVar4 >> 0x1f ^ 0xffffffffU);
    uVar1 = *(uint *)(ph::gEngine + 0x2e58);
    *(bool *)(ph::gEngine + 0x2e5c) = param_5 == '\x01';
    *(uint *)(lVar3 + 0x2e58) = uVar4;
    if (uVar1 != uVar4) {
      *(undefined8 *)(lVar3 + 0x2e68) = 0;
      *(undefined8 *)(lVar3 + 0x2e60) = 0;
    }
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2a50));
    lVar2 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
    fVar5 = 0.0;
    if (0.0 <= param_1) {
      fVar5 = param_1;
    }
    fVar6 = 35.0;
    if (fVar5 <= 35.0) {
      fVar6 = fVar5;
    }
    *(float *)(lVar2 + 0x174) = fVar6 * 0.001;
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0xc0));
    lVar2 = ph::gEngine;
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
    *(bool *)(lVar2 + 0x14a) = param_4 == 1 || param_5 == '\x01';
    std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0xc0));
    lVar2 = ph::gEngine;
    if ((param_4 != 2) && (uVar1 == 2)) {
      std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
      fVar7 = *(float *)(lVar2 + 0xec);
      fVar6 = *(float *)(lVar2 + 0xf0);
      fVar9 = *(float *)(lVar2 + 0xe8);
      fVar10 = fVar9 + fVar6 * 0.0;
      fVar8 = fVar6 * -0.0 - fVar7;
      fVar5 = fVar7 * -0.0 + fVar9 * 0.0;
      fVar10 = fVar10 + fVar10;
      fVar8 = fVar8 + fVar8;
      fVar5 = fVar5 + fVar5;
      fVar5 = atan2f(-(-(fVar6 * fVar10) + fVar5 * fVar7 + *(float *)(lVar2 + 0xf4) * fVar8 + 0.0),
                     -(*(float *)(lVar2 + 0xf4) * fVar5 + -1.0 + -(fVar7 * fVar8) + fVar10 * fVar9))
      ;
      sincosf(fVar5 * -0.5,&local_44,&local_48);
      *(float *)(lVar2 + 0x104) = local_48;
      *(float *)(lVar2 + 0xf8) = local_44 * 0.0;
      *(float *)(lVar2 + 0xfc) = local_44;
      *(float *)(lVar2 + 0x100) = local_44 * 0.0;
      *(undefined1 *)(lVar2 + 0x148) = 0;
      std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0xc0));
      return;
    }
  }
  return;
}


