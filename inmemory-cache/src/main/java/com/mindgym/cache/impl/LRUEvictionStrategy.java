package com.mindgym.cache.impl;

import com.mindgym.cache.EvictionStrategy;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LRUEvictionStrategy implements EvictionStrategy {
  private Map<String, CacheNode> cache = new ConcurrentHashMap();
  private CacheNode head;
  private CacheNode tail;

  @Override
  public void onPut(CacheEntry cacheEntry) {
    CacheNode cacheNode = CacheNode.builder().cacheEntry(cacheEntry).build();
    cacheNode.setNext(head);
    if(head != null) {
      head.setPrev(cacheNode);
    }
    head = cacheNode;
    if(tail == null) {
      tail = head;
    }
    cache.put(cacheEntry.getKey(), cacheNode);
  }

  @Override
  public void onGet(CacheEntry cacheEntry) {
    if(cache.containsKey(cacheEntry.getKey())) {
      moveToTop(cacheEntry);
    }
  }

  @Override
  public void onDelete(CacheEntry cacheEntry) {
    if(cache.containsKey(cacheEntry.getKey())) {
      CacheNode cacheNode = cache.get(cacheEntry.getKey());
      if(cacheNode.getPrev() != null)
        cacheNode.getPrev().setNext(cacheNode.getNext());
      if(cacheNode.getNext() != null)
        cacheNode.getNext().setPrev(cacheNode.getPrev());

      if(cacheNode.getPrev() == null) {
        head = cacheNode.getNext();
      }
      if(cacheNode.getNext() == null) {
        tail = cacheNode.getPrev();
      }
    }
  }

  private void moveToTop(CacheEntry cacheEntry) {
    CacheNode curNode = cache.get(cacheEntry.getKey());
    if(curNode == head) {
      return;
    }
    curNode.getPrev().setNext(curNode.getNext());
    if(curNode.getNext() != null) {
      curNode.getNext().setPrev(curNode.getPrev());
    }
    if(tail == curNode) {
      tail = curNode.getPrev();
    }
    head.setPrev(curNode);
    curNode.setNext(head);
    head = curNode;
  }

  @Override
  public String evict() {
    return removeFromBottom();
  }

  private String removeFromBottom() {
    if(tail == null) {
      return null;
    }
    CacheNode evictedNode = tail;
    tail = tail.getPrev();
    evictedNode.setPrev(null);
    evictedNode.setNext(null);
    cache.remove(evictedNode.getCacheEntry().getKey());
    if(cache.size() == 0) {
      head = tail =null;
    }
    return evictedNode.getCacheEntry().getKey();
  }
}
