package dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class UserDto {
    private String user_name;
    private String email;
    private String password;
    private String user_type;
}
