// Java_dev_pulsar_home_VrEngineNative_create @ 0x00144c00

VrEngine * Java_dev_pulsar_home_VrEngineNative_create(void)

{
  VrEngine *this;
  
  this = ph::gEngine;
  if (ph::gEngine == (VrEngine *)0x0) {
    this = operator_new(0x3ec8);
                    /* try { // try from 00144c20 to 00144c27 has its CatchHandler @ 00144c3c */
    ph::VrEngine::VrEngine(this);
  }
  ph::gEngine = this;
  return this;
}


