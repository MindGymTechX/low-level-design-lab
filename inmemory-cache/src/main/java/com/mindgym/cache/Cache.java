package com.mindgym.cache;

public interface Cache {

  void put(String k ,String v);
  String get(String k);
  String delete(String k);
  int size();
}
