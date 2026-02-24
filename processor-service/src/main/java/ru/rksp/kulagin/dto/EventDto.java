package ru.rksp.kulagin.dto;

import java.time.LocalDateTime;

public class EventDto {
    private String идентификатор;
    private String фамилия;
    private String имя;
    private String группа;
    private LocalDateTime датаСобытия;

    public String getИдентификатор() {
        return идентификатор;
    }

    public void setИдентификатор(String идентификатор) {
        this.идентификатор = идентификатор;
    }

    public String getФамилия() {
        return фамилия;
    }

    public void setФамилия(String фамилия) {
        this.фамилия = фамилия;
    }

    public String getИмя() {
        return имя;
    }

    public void setИмя(String имя) {
        this.имя = имя;
    }

    public String getГруппа() {
        return группа;
    }

    public void setГруппа(String группа) {
        this.группа = группа;
    }

    public LocalDateTime getДатаСобытия() {
        return датаСобытия;
    }

    public void setДатаСобытия(LocalDateTime датаСобытия) {
        this.датаСобытия = датаСобытия;
    }
}
