package com.cyberspectraa.spacesoul.client;
/** Runtime export of editable Kestrel source. 16 model units = 1 block. */
final class KestrelGeometry {
    record Cube(float x0,float y0,float z0,float x1,float y1,float z1,float px,float py,float pz,float rx,float ry,float rz,int color){}
    record Group(boolean tilting,float x,float y,float z,Cube[] cubes){}
    static final Group[] GROUPS={
        new Group(false,0f,0f,0f,new Cube[]{
            new Cube(-14f,10f,-32f,14f,16f,43f,0f,13f,5.5f,0f,0f,0f,0x5e6771),
            new Cube(-10f,6f,-45f,10f,10f,52f,0f,8f,3.5f,0f,0f,0f,0x5e6771),
            new Cube(-11f,12f,-47f,11f,16f,-32f,0f,14f,-39.5f,0f,0f,0f,0xc1c6cb),
            new Cube(-8f,13f,-60f,8f,21f,-47f,0f,17f,-53.5f,0f,0f,0f,0xc1c6cb),
            new Cube(-6f,14f,-64f,6f,20f,-60f,0f,17f,-62f,0f,0f,0f,0xc1c6cb),
            new Cube(-11f,12f,43f,11f,24f,55f,0f,18f,49f,0f,0f,0f,0xc1c6cb),
            new Cube(-8f,12f,55f,8f,22f,64f,0f,17f,59.5f,0f,0f,0f,0xc1c6cb),
            new Cube(-6f,14f,64f,6f,20f,68f,0f,17f,66f,0f,0f,0f,0x304c59),
            new Cube(-9f,25f,-6f,9f,29f,42f,0f,27f,18f,0f,0f,0f,0xc1c6cb),
            new Cube(-9f,24f,40f,9f,28f,56f,0f,24f,40f,10f,0f,0f,0xc1c6cb),
            new Cube(-17f,15f,-11f,-14f,21f,22f,-15.5f,18f,5.5f,0f,0f,0f,0x5e6771),
            new Cube(14f,15f,-11f,17f,21f,22f,15.5f,18f,5.5f,0f,0f,0f,0x5e6771),
            new Cube(-14f,16f,-4f,14f,25f,43f,0f,20.5f,19.5f,0f,0f,0f,0x5e6771)
        }),
        new Group(false,0f,0f,0f,new Cube[]{
            new Cube(-13f,15f,-44f,13f,17f,-4f,0f,16f,-24f,0f,0f,0f,0x858f99),
            new Cube(-13f,17f,-44f,-11f,29f,-4f,-12f,23f,-24f,0f,0f,0f,0xc1c6cb),
            new Cube(11f,17f,-44f,13f,29f,-4f,12f,23f,-24f,0f,0f,0f,0xc1c6cb),
            new Cube(-13f,17f,-44f,13f,29f,-42f,0f,23f,-43f,0f,0f,0f,0xc1c6cb),
            new Cube(-13f,17f,-6f,13f,51f,-4f,0f,34f,-5f,0f,0f,0f,0x858f99),
            new Cube(-13f,51f,-42f,13f,54f,-6f,0f,52.5f,-24f,0f,0f,0f,0xc1c6cb),
            new Cube(-13f,29f,-44f,-11f,51f,-42f,-12f,40f,-43f,0f,0f,0f,0x858f99),
            new Cube(-13f,29f,-8f,-11f,51f,-6f,-12f,40f,-7f,0f,0f,0f,0x858f99),
            new Cube(-13f,29f,-42f,-11f,51f,-8f,-12f,40f,-25f,0f,0f,0f,0x527f98),
            new Cube(11f,29f,-44f,13f,51f,-42f,12f,40f,-43f,0f,0f,0f,0x858f99),
            new Cube(11f,29f,-8f,13f,51f,-6f,12f,40f,-7f,0f,0f,0f,0x858f99),
            new Cube(11f,29f,-42f,13f,51f,-8f,12f,40f,-25f,0f,0f,0f,0x527f98),
            new Cube(-11f,29f,-44f,11f,51f,-42f,0f,40f,-43f,0f,0f,0f,0x527f98),
            new Cube(-6f,17f,-29f,6f,19f,-18f,0f,18f,-23.5f,0f,0f,0f,0x5e6771),
            new Cube(-6f,19f,-20f,6f,38f,-18f,0f,28.5f,-19f,0f,0f,0f,0x5e6771),
            new Cube(-10f,25f,-41f,10f,29f,-36f,0f,27f,-38.5f,0f,0f,0f,0x304c59)
        }),
        new Group(false,0f,0f,0f,new Cube[]{
            new Cube(-12f,2f,-37f,-8f,10f,-31f,-10f,6f,-34f,0f,0f,0f,0x5e6771),
            new Cube(-13f,0f,-40f,-7f,2f,-28f,-10f,1f,-34f,0f,0f,0f,0x5e6771),
            new Cube(-12f,2f,40f,-8f,10f,46f,-10f,6f,43f,0f,0f,0f,0x5e6771),
            new Cube(-13f,0f,37f,-7f,2f,49f,-10f,1f,43f,0f,0f,0f,0x5e6771),
            new Cube(8f,2f,-37f,12f,10f,-31f,10f,6f,-34f,0f,0f,0f,0x5e6771),
            new Cube(7f,0f,-40f,13f,2f,-28f,10f,1f,-34f,0f,0f,0f,0x5e6771),
            new Cube(8f,2f,40f,12f,10f,46f,10f,6f,43f,0f,0f,0f,0x5e6771),
            new Cube(7f,0f,37f,13f,2f,49f,10f,1f,43f,0f,0f,0f,0x5e6771)
        }),
        new Group(false,-20f,18f,6f,new Cube[]{
            new Cube(-25f,11f,-11f,-17f,25f,22f,-21f,18f,5.5f,0f,0f,0f,0xa2a7ac),
            new Cube(-24f,25f,-8f,-17f,28f,19f,-20.5f,26.5f,5.5f,0f,0f,0f,0xa2a7ac),
            new Cube(-24f,13f,22f,-17f,24f,25f,-20.5f,18.5f,23.5f,0f,0f,0f,0xa2a7ac)
        }),
        new Group(false,-14f,18f,-34f,new Cube[]{
            new Cube(-25f,15f,-39f,-11f,23f,-29f,-18f,19f,-34f,0f,0f,0f,0xc1c6cb),
            new Cube(-29f,15f,-38f,-24f,23f,-30f,-26.5f,19f,-34f,0f,0f,0f,0x5e6771)
        }),
        new Group(true,-28f,19f,-34f,new Cube[]{
            new Cube(-33f,9f,-40f,-23f,30f,-28f,-28f,19.5f,-34f,0f,0f,0f,0xc1c6cb),
            new Cube(-32f,5f,-39f,-24f,9f,-29f,-28f,7f,-34f,0f,0f,0f,0x304c59),
            new Cube(-32f,30f,-39f,-24f,33f,-29f,-28f,31.5f,-34f,0f,0f,0f,0x858f99),
            new Cube(-35f,16f,-37f,-33f,22f,-31f,-34f,19f,-34f,0f,0f,0f,0x5e6771)
        }),
        new Group(false,-14f,18f,43f,new Cube[]{
            new Cube(-25f,15f,38f,-14f,23f,48f,-19.5f,19f,43f,0f,0f,0f,0xc1c6cb),
            new Cube(-29f,15f,39f,-24f,23f,47f,-26.5f,19f,43f,0f,0f,0f,0x5e6771)
        }),
        new Group(true,-28f,19f,43f,new Cube[]{
            new Cube(-33f,9f,37f,-23f,30f,49f,-28f,19.5f,43f,0f,0f,0f,0xc1c6cb),
            new Cube(-32f,5f,38f,-24f,9f,48f,-28f,7f,43f,0f,0f,0f,0x304c59),
            new Cube(-32f,30f,38f,-24f,33f,48f,-28f,31.5f,43f,0f,0f,0f,0x858f99),
            new Cube(-35f,16f,40f,-33f,22f,46f,-34f,19f,43f,0f,0f,0f,0x5e6771)
        }),
        new Group(false,20f,18f,6f,new Cube[]{
            new Cube(17f,11f,-11f,25f,25f,22f,21f,18f,5.5f,0f,0f,0f,0xa2a7ac),
            new Cube(17f,25f,-8f,24f,28f,19f,20.5f,26.5f,5.5f,0f,0f,0f,0xa2a7ac),
            new Cube(17f,13f,22f,24f,24f,25f,20.5f,18.5f,23.5f,0f,0f,0f,0xa2a7ac)
        }),
        new Group(false,14f,18f,-34f,new Cube[]{
            new Cube(11f,15f,-39f,25f,23f,-29f,18f,19f,-34f,0f,0f,0f,0xc1c6cb),
            new Cube(24f,15f,-38f,29f,23f,-30f,26.5f,19f,-34f,0f,0f,0f,0x5e6771)
        }),
        new Group(true,28f,19f,-34f,new Cube[]{
            new Cube(23f,9f,-40f,33f,30f,-28f,28f,19.5f,-34f,0f,0f,0f,0xc1c6cb),
            new Cube(24f,5f,-39f,32f,9f,-29f,28f,7f,-34f,0f,0f,0f,0x304c59),
            new Cube(24f,30f,-39f,32f,33f,-29f,28f,31.5f,-34f,0f,0f,0f,0x858f99),
            new Cube(33f,16f,-37f,35f,22f,-31f,34f,19f,-34f,0f,0f,0f,0x5e6771)
        }),
        new Group(false,14f,18f,43f,new Cube[]{
            new Cube(14f,15f,38f,25f,23f,48f,19.5f,19f,43f,0f,0f,0f,0xc1c6cb),
            new Cube(24f,15f,39f,29f,23f,47f,26.5f,19f,43f,0f,0f,0f,0x5e6771)
        }),
        new Group(true,28f,19f,43f,new Cube[]{
            new Cube(23f,9f,37f,33f,30f,49f,28f,19.5f,43f,0f,0f,0f,0xc1c6cb),
            new Cube(24f,5f,38f,32f,9f,48f,28f,7f,43f,0f,0f,0f,0x304c59),
            new Cube(24f,30f,38f,32f,33f,48f,28f,31.5f,43f,0f,0f,0f,0x858f99),
            new Cube(33f,16f,40f,35f,22f,46f,34f,19f,43f,0f,0f,0f,0x5e6771)
        })
    };
    private KestrelGeometry(){}
}
