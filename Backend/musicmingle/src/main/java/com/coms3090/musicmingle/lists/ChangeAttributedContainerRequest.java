package com.coms3090.musicmingle.lists;

public class ChangeAttributedContainerRequest {

    private AttributedContainer old;
    private AttributedContainer newOne;

    public ChangeAttributedContainerRequest(){}

    public ChangeAttributedContainerRequest(AttributedContainer old, AttributedContainer newOne){
        this.old = old;
        this.newOne = newOne;
    }

    public AttributedContainer getOld() {
        return old;
    }

    public void setOld(AttributedContainer old) {
        this.old = old;
    }

    public AttributedContainer getNewOne() {
        return newOne;
    }

    public void setNewOne(AttributedContainer newOne) {
        this.newOne = newOne;
    }



}
