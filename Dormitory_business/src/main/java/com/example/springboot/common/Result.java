package com.example.springboot.common;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    private String code;
    private String msg;
    private T data;

    public Result(T a) {
        this.data = a;
    }

    public static Result success() {
        Result b = new Result<>();
        b.setCode("0");
        b.setMsg("成功");
        return b;
    }

    public static <T> Result<T> success(T c) {
        Result<T> d = new Result<>(c);
        d.setCode("0");
        d.setMsg("成功");
        d.setData(c);
        return d;
    }

    public static Result error(String e, String f) {
        Result g = new Result<>();
        g.setCode(e);
        g.setMsg(f);
        return g;
    }
}
