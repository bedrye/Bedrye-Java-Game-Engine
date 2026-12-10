package com.bedrye.bjge.GameEngine.Scripts;

import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;
import com.bedrye.bjge.GameEngine.Util.Annotation.InspectorVisible;
import com.bedrye.bjge.GameEngine.Util.BJETexture;

import java.lang.ref.WeakReference;

public class TestBehaviour extends MainBehaviour{

    public String publicString ="test";
    @InspectorVisible
    private String visibleString="test2";
    private String invisibleString="test3";
    public Object3DAbstract obj;

    public WeakReference<Object3DAbstract> stringWeakReference ;
    public WeakReference<BJETexture> aWeakReference ;
    @Override
    public void init(){
        System.out.println(stringWeakReference.get().getName());


    }

    @Override
    public void update(){
        //System.out.println("I work");


    }

}
