package com.epam.codevalservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentQuestionId implements Serializable {

    private String assessmentId;
    private String questionId;
}
