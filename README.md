# MedExpress application

Rest APi with 3 endpoints:

1. GET endpoint `/consultation-questions/{productId}` that takes a path parameter `productId`
2. POST endpoint `/submit-consultation-answers` that takes a request body with the product id and the answers
    to the product questions

## How to run

This is a Maven application that can be run in IntelliJ or any other IDE of you choice.
To run it, go to [MedExpressApplication.java](src/main/java/org/helios/MedExpressApplication.java),
and run the main method.

That will start the service up, and you can check it by going to http://localhost:8084/med-express/consultation/swagger-ui/index.html#/

There you have access to both endpoints, which you can play with.

Currently, the only product id is the one for the Genovian Pear product, with id `genovian-pear`.

## Decisions and trade-offs

I have sued Java 11, as it is the version of Java I have been using during the last few years.
I have used Spring Boot, as I am familiar with it, and I have used Swagger UI as I have some experience with it,
and it simplifies how to test the service.

I have added all the logic on how to validate the answers for each question, and how to reject or not the
consultation for the medication in the JSON, keeping the actual code as agnostic as possible to any product.

When validating the answers, I have separated the logic there in two parts:
1. Validate if all the questions have been answered with valid answers.
   - All mandatory questions are answered
   - Questions with a list of options to choose from are answered with values from that list
   - Question expecting numbers get numbers as their answers
2. Then, validate the answers to assess if the consultation rejects the customer or not

Doing it this way we make sure all questions are answered properly before making any medical assessment.

### Example of GET request to fetch questions

Curl request to test the GET endpoint
```
curl -X 'GET' \
  'http://localhost:8084/med-express/consultation/consultation-questions/genovian-pear' \
  -H 'accept: */*'
```

### Example of POST request to submit answers

To test the POST endpoint, you need to build a request body with the answers.

For each answer, you need to provide
the `questionId`, which is included in the response from the call to the GET endpoint to fetch the questions.
I could have included the question texts instead of question ids here, so building the request would be easier
to read and test, but that is more likely to lead to errors (typos, etc.) and using ids instead of question texts
is the approach the real application would use.

For a set of questions like
```
[
  {
    "questionId": "genovian-pear-1",
    "question": "Name",
    "questionType": "FREE_TEXT",
    "choices": null,
    "lowerLimit": null,
    "upperLimit": null,
    "answersToReject": null,
    "rejectionMessage": null,
    "mandatory": true,
    "subQuestions": null
  },
  {
    "questionId": "genovian-pear-2",
    "question": "Date of birth",
    "questionType": "FREE_TEXT",
    "choices": null,
    "lowerLimit": null,
    "upperLimit": null,
    "answersToReject": null,
    "rejectionMessage": null,
    "mandatory": true,
    "subQuestions": null
  }
]
```

The CURL request for the POST endpoint would be
```
curl -X 'POST' \
  'http://localhost:8084/med-express/consultation/submit-consultation-answers' \
  -H 'accept: */*' \
  -H 'Content-Type: application/json' \
  -d '{
  "productId": "genovian-pear",
  "answers": [
    {
      "questionId": "genovian-pear-1",
      "answers": [
        "John Doe"
      ]
    },
    {
      "questionId": "genovian-pear-2",
      "answers": [
        "01/01/2001"
      ]
    }
  ]
}'
```