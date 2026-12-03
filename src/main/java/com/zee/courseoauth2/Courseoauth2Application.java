package com.zee.courseoauth2;

import lombok.Getter;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeansException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

@SpringBootApplication
public class Courseoauth2Application implements ApplicationContextAware {

	@Getter
	private static ApplicationContext context;

	public static void main(String[] args) {
		SpringApplication.run(Courseoauth2Application.class, args);
	}

	@Override
	public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
		context = applicationContext;
	}
}
