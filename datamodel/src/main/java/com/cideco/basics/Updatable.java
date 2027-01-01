package com.cideco.basics;

public interface Updatable<T extends Updatable<?>> {

	public T update(T update);
	
}
