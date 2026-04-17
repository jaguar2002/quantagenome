package com.demo.genome.util;

import java.util.List;

public class JsonUtil {

    public static String esc(String value){
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    public static String str(String value){
        return "\"" + esc(value) + "\"";
    }

    public static String stringArray(List<String> values){
        StringBuilder sb = new StringBuilder("[");
        for(int i = 0; i < values.size();i++){
            if(i > 0) sb.append(", ");
            sb.append(str(values.get(i)));
        }
        return sb.append("]").toString();
    }

    public static String doubleArray(double[] values){
        StringBuilder sb = new StringBuilder("[");
        for(int i = 0;i < values.length;i++){
            if(i > 0) sb.append(", ");
            sb.append(String.format(java.util.Locale.US, "%.4f", values[i]));
        }
        return sb.append("]").toString();
    }





}
