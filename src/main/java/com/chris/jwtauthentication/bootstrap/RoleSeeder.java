package com.chris.jwtauthentication.bootstrap;

import com.chris.jwtauthentication.enums.RoleEnum;
import com.chris.jwtauthentication.models.Role;
import com.chris.jwtauthentication.repositories.RoleRepository;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

@Component
public class RoleSeeder implements ApplicationListener<ContextRefreshedEvent> {
    private final RoleRepository roleRepository;

    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    private void loadRoles(){
        RoleEnum [] roleEnums = new RoleEnum[]{RoleEnum.USER, RoleEnum.ADMIN, RoleEnum.SUPERADMIN};
        Map<RoleEnum, String> roleDescriptionMap = Map.of(
                RoleEnum.USER, "Default user role",
                RoleEnum.ADMIN, "Administrator role",
                RoleEnum.SUPERADMIN, "Super Administrator role"
        );

        Arrays.stream(roleEnums).forEach((role)->{
            //try to find if role exists in db
            Optional<Role> optionalRole = roleRepository.findByName(role);
            optionalRole.ifPresentOrElse(System.out::println,()->{
                Role roleToCreate = new Role();
                roleToCreate.setName(role);
                roleToCreate.setDescription(roleDescriptionMap.get(role));
                roleRepository.saveAndFlush(roleToCreate);
            });
        });
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        this.loadRoles();
    }

    @Override
    public boolean supportsAsyncExecution() {
        return ApplicationListener.super.supportsAsyncExecution();
    }
}
