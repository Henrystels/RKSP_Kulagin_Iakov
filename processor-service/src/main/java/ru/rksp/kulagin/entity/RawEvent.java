package ru.rksp.kulagin.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "сырые_события_студентов")
public class RawEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "идентификатор")
    private Long идентификатор;

    @Column(name = "фамилия")
    private String фамилия;

    @Column(name = "имя")
    private String имя;

    @Column(name = "группа")
    private String группа;

    @Column(name = "дата_события")
    private LocalDateTime датаСобытия;

    @Column(name = "время_получения")
    private LocalDateTime времяПолучения;

    public Long getИдентификатор() {
        return идентификатор;
    }

    public void setИдентификатор(Long идентификатор) {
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

    public LocalDateTime getВремяПолучения() {
        return времяПолучения;
    }

    public void setВремяПолучения(LocalDateTime времяПолучения) {
        this.времяПолучения = времяПолучения;
    }
}
