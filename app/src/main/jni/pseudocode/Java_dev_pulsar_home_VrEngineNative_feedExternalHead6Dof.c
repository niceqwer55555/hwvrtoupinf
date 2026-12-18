// Java_dev_pulsar_home_VrEngineNative_feedExternalHead6Dof @ 0x00139d90

void Java_dev_pulsar_home_VrEngineNative_feedExternalHead6Dof
               (float param_1,float param_2,float param_3,float param_4,undefined4 param_5,
               undefined4 param_6,undefined4 param_7)

{
  char cVar1;
  long lVar2;
  long lVar3;
  float fVar4;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar3 = ph::gEngine;
  fVar4 = SQRT(param_2 * param_2 + param_1 * param_1 + param_3 * param_3 + param_4 * param_4);
  if (1e-07 <= fVar4) {
    fVar4 = 1.0 / fVar4;
    param_1 = fVar4 * param_1;
    param_2 = fVar4 * param_2;
    param_3 = fVar4 * param_3;
    fVar4 = fVar4 * param_4;
  }
  else {
    param_1 = 0.0;
    param_2 = 0.0;
    param_3 = 0.0;
    fVar4 = 1.0;
  }
  cVar1 = *(char *)(ph::gEngine + 0x2dc0);
  *(float *)(ph::gEngine + 0x2dc8) = param_1;
  *(float *)(lVar3 + 0x2dcc) = param_2;
  *(float *)(lVar3 + 0x2dd0) = param_3;
  *(float *)(lVar3 + 0x2dd4) = fVar4;
  if (cVar1 == '\0') {
    *(float *)(lVar3 + 0x2df0) = fVar4;
    *(undefined4 *)(lVar3 + 0x2df4) = param_5;
    *(undefined4 *)(lVar3 + 0x2df8) = param_6;
    *(undefined4 *)(lVar3 + 0x2dfc) = param_7;
    *(float *)(lVar3 + 0x2de4) = -param_1;
    *(float *)(lVar3 + 0x2de8) = -param_2;
    *(float *)(lVar3 + 0x2dec) = -param_3;
    *(undefined1 *)(lVar3 + 0x2dc0) = 1;
  }
  *(undefined4 *)(lVar3 + 0x2dd8) = param_5;
  *(undefined4 *)(lVar3 + 0x2ddc) = param_6;
  *(undefined4 *)(lVar3 + 0x2de0) = param_7;
  *(undefined4 *)(lVar3 + 0x2dc4) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x2a50));
  return;
}


