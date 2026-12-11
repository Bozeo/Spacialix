package com.spacialix.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class Observable {
	protected List<Observer> observers;
	
	public Observable() {
        this.observers = new ArrayList<Observer>();
    }
	
	/**
     * Registers a new observer if it is not null and not already subscribed.
     *
     * @param observer observer to register
     */
	public void add(Observer observer) {
		if (observer != null && !this.observers.contains(observer)) {
            this.observers.add(observer);
        }
	}
	
	public void del(Observer observer) {
		this.observers.remove(observer);
	}
	
	/**
     * Notifies all registered observers of a state change.
     */
	public void notifyObservers() {
		for(Observer observer : this.observers){
			observer.update();
		}
	}
}
