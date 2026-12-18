// Java_dev_pulsar_home_VrEngineNative_initSurface @ 0x00139520

uint Java_dev_pulsar_home_VrEngineNative_initSurface
               (undefined8 param_1,undefined8 param_2,long param_3,int param_4,int param_5)

{
  uint uVar1;
  ANativeWindow *pAVar2;
  
  uVar1 = 0;
  if ((param_3 != 0) && (ph::gEngine != (VrEngine *)0x0)) {
    pAVar2 = (ANativeWindow *)ANativeWindow_fromSurface(param_1,param_3);
    uVar1 = 0;
    if (pAVar2 != (ANativeWindow *)0x0) {
      uVar1 = ph::VrEngine::initEgl(ph::gEngine,pAVar2,param_4,param_5);
      uVar1 = uVar1 & 1;
    }
  }
  return uVar1;
}


