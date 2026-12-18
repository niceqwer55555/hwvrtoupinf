// Java_dev_pulsar_home_VrEngineNative_setControllerGrab @ 0x00145f78

bool Java_dev_pulsar_home_VrEngineNative_setControllerGrab
               (undefined8 param_1,undefined8 param_2,bool param_3,char param_4)

{
  bool bVar1;
  int local_58;
  
  bVar1 = ph::gEngine != 0;
  if (bVar1) {
    ph::VrEngine::handleControllerButton((int)ph::gEngine,param_3);
  }
  return bVar1 && (local_58 != 0 && param_4 != '\x01');
}


