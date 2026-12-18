// Java_dev_pulsar_home_VrEngineNative_consumeRenderStats @ 0x00146330

undefined8 Java_dev_pulsar_home_VrEngineNative_consumeRenderStats(long *param_1)

{
  long lVar1;
  undefined8 uVar2;
  int local_60 [12];
  
  lVar1 = ph::gEngine;
  local_60[8] = 0;
  local_60[9] = 0;
  local_60[2] = 0;
  local_60[3] = 0;
  local_60[0] = 0;
  local_60[1] = 0;
  local_60[6] = 0;
  local_60[7] = 0;
  local_60[4] = 0;
  local_60[5] = 0;
  if (ph::gEngine != 0) {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
                    /* try { // try from 00146374 to 0014637f has its CatchHandler @ 001463d8 */
    ph::RenderTimingStats::consume((RenderTimingStats *)(ph::gEngine + 0x33c8),local_60);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  }
  uVar2 = (**(code **)(*param_1 + 0x598))(param_1,10);
  (**(code **)(*param_1 + 0x698))(param_1,uVar2,0,10,local_60);
  return uVar2;
}


