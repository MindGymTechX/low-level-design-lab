package com.mindgym.cache.impl;

import com.mindgym.cache.Cache;
import com.mindgym.cache.EvictionStrategy;
import com.mindgym.cache.EvictionStrategy.CacheEntry;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import lombok.Builder;
import lombok.Builder.Default;

@Builder
public class InMemoryCache implements Cache {
  @Default
  private Map<String, CacheEntry> store = new ConcurrentHashMap<>();
  private int capacity;
  private EvictionStrategy evictionStrategy;
  private final ReentrantLock lock = new ReentrantLock();

  @Override
  public void put(String k, String v) {
      lock.lock();
      try {
        boolean isEvictionReq = store.size() >= capacity;
        if (isEvictionReq) {
          String keySelected = evictionStrategy.evict();
          store.remove(keySelected);
        }
        CacheEntry cacheEntry = CacheEntry.builder().key(k).value(v).build();
        evictionStrategy.onPut(cacheEntry);
        store.put(k, cacheEntry);
      } finally {
        lock.unlock();
      }
  }

  @Override
  public String get(String k) {
      CacheEntry entry = store.get(k);
      if(entry == null) {
        return null;
      }
      lock.lock();
      try {
          evictionStrategy.onGet(entry);
        } finally {
          lock.unlock();
      }
      return entry.getValue();
  }

  @Override
  public String delete(String k) {
        lock.lock();
        try {
          CacheEntry value = store.remove(k);
          evictionStrategy.onDelete(CacheEntry.builder().key(k).build());
          if(value == null) {
            return null;
          }
          return value.getValue();
        } finally {
          lock.unlock();
        }
  }

  @Override
  public int size() {
    return store.size();
  }
}
