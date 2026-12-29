package com.guigugame.modbridge;
class IdleTest{
 public static void main(String[] args){
  assert !StorageState31.busy(2,10,"game",2,10,"game",-1);
  assert !StorageState31.busy(2,10,"game",2,12,"game:modmanager",-1);
  assert !StorageState31.busy(2,10,"game",3,12,"game",-1);
  assert !StorageState31.busy(2,10,"game",2,12,"game",12);
  assert StorageState31.busy(2,10,"game",2,12,"game",11);
  assert StorageState31.busy(2,10,"game",2,12,"game",-1);
  System.out.println("PASS process identity & idle state");
 }
}
