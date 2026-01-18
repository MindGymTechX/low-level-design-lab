package com.mindgym.cache;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

public interface EvictionStrategy {

  void onPut(CacheEntry cacheEntry);
  void onGet(CacheEntry cacheEntry); //record the accessed keys
  void onDelete(CacheEntry cacheEntry); //record the accessed keys
  String evict(); //Return the key that needs to be deleted


  @Builder
  @Getter
  @Setter
  class CacheEntry {
    private String key;
    private String value;
  }

  @Builder
  @Getter
  @Setter
  class CacheNode {
    private CacheEntry cacheEntry;
    private CacheNode next;
    private CacheNode prev;
  }
}
