package com.nanor.inventorysystem.dtos.user;

public class
ApiResponseDTO {

    private final String message;
    private final Boolean status;


    public ApiResponseDTO(String message, Boolean status){
        this.message = message;
        this.status = status;

    }

    public String getMessage(){return message;}
    public Boolean getStatus(){return status;}

}
