spring.application.name=ck-uc-developer-situational-intelligence
server.port=9044

spring.config.import=optional:configserver:http://localhost:9998
spring.cloud.config.username=admin
spring.cloud.config.password=admin

spring.cloud.config.label=latest
spring.profiles.active=@spring.profiles.active@

management.endpoints.web.discovery.enabled=false
management.endpoints.web.exposure.include=health
management.endpoint.health.show-details=always
management.health.elasticsearch.enabled=false
management.endpoint.health.probes.enabled=true

##### Eureka Properties #####
eureka.instance.secure-port-enabled=true
eureka.instance.secure-port=${server.port}
eureka.instance.statusPageUrl=https://localhost:${server.port}/info
eureka.instance.healthCheckUrl=https://localhost:${server.port}/health
eureka.instance.homePageUrl=https://localhost:${server.port}/
eureka.instance.prefer-ip-address=true
eureka.client.registerWithEureka=true
eureka.client.securedPortEnabled=true
eureka.client.fetchRegistry=true
eureka.client.serviceUrl.defaultZone=https://admin:admin@localhost:8761/eureka/
eureka.client.lease.duration=30

#actuators
#management.security.enabled=false
#management.endpoints.web.exposure.include=*

#logs
logs.filepath=../logs

#whitelabel error
server.error.whitelabel.enabled=false

