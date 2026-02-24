package ru.rksp.kulagin.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EventDto {

    @JsonProperty("идентификатор")
    @JsonAlias({"идентификатор"})
    private String идентификатор;

    @JsonProperty("фамилия")
    @JsonAlias({"фамилия"})
    private String фамилия;

    @JsonProperty("имя")
    @JsonAlias({"имя"})
    private String имя;

    @JsonProperty("группа")
    @JsonAlias({"группа"})
    private String группа;

    @JsonProperty("датаСобытия")
    @JsonAlias({"датаСобытия", "дата_события", "датасобытия"})
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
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
