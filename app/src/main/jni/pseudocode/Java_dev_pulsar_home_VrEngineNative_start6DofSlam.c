// Java_dev_pulsar_home_VrEngineNative_start6DofSlam @ 0x0013a6f0

uint Java_dev_pulsar_home_VrEngineNative_start6DofSlam
               (long *param_1,undefined8 param_2,long param_3)

{
  int iVar1;
  uint uVar2;
  uchar *__s;
  
  uVar2 = 0;
  if ((param_3 != 0) && (ph::gEngine != 0)) {
    iVar1 = (**(code **)(*param_1 + 0x558))(param_1,param_3);
    if (iVar1 == 0x27e0) {
      __s = operator_new(0x27e0);
      memset(__s,0,0x27e0);
                    /* try { // try from 0013a764 to 0013a78b has its CatchHandler @ 0013a7b4 */
      (**(code **)(*param_1 + 0x640))(param_1,param_3,0,0x27e0,__s);
      uVar2 = ph::Pulsar6DofRuntime::startSlam
                        ((Pulsar6DofRuntime *)(ph::gEngine + 0x1a8),__s,0x27e0);
      uVar2 = uVar2 & 1;
      operator_delete(__s);
    }
    else {
      uVar2 = 0;
    }
  }
  return uVar2;
}


