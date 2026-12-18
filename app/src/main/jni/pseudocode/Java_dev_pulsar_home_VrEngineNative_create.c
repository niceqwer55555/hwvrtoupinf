// Java_dev_pulsar_home_VrEngineNative_create @ 0x001394d0

VrEngine * Java_dev_pulsar_home_VrEngineNative_create(void)

{
  VrEngine *this;
  
  this = ph::gEngine;
  if (ph::gEngine == (VrEngine *)0x0) {
    this = operator_new(0x2e70);
                    /* try { // try from 001394f0 to 001394f7 has its CatchHandler @ 0013950c */
    ph::VrEngine::VrEngine(this);
  }
  ph::gEngine = this;
  return this;
}


