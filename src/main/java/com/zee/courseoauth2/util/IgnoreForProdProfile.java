package com.zee.courseoauth2.util;


/**
 * @dev : Ezekiel Eromosei
 * @date : 03 Dec, 2026
 */

public class IgnoreForProdProfile {

    @Override
    public boolean equals(Object value){
        if(value == null){
            return true;
        }
        return ProfileHolder.isProdActive();
    }

    @Override
    public int hashCode(){
        return 42;
    }
}
