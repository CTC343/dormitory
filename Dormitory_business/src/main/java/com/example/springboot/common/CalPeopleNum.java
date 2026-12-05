package com.example.springboot.common;

import com.example.springboot.entity.DormRoom;

public class CalPeopleNum {
    public static int calNum(DormRoom a) {
        int b = 0;
        if (a.getFirstBed() != null) {
            b++;
        }
        if (a.getSecondBed() != null) {
            b++;
        }
        if (a.getThirdBed() != null) {
            b++;
        }
        if (a.getFourthBed() != null) {
            b++;
        }
        return b;
    }
}
