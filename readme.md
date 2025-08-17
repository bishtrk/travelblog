

-----------------
wp api. userid=user, password=pass
http://localhost:10004/wp-json/wp/v2/posts

POST http://localhost:10004/wp-json/wp/v2/posts
Content-Type: application/json
Authorization: Basic base64(username:application_password)

{
"title": "My New Post",
"content": "This is the content of the post.",
"status": "publish"
}

======
Endpoint	Description
GET /wp-json/	REST API root
GET /wp-json/wp/v2/posts	Get a list of posts
GET /wp-json/wp/v2/posts/{id}	Get a single post
POST /wp-json/wp/v2/posts	Create a new post (requires auth)
PUT /wp-json/wp/v2/posts/{id}	Update an existing post (requires auth)
DELETE /wp-json/wp/v2/posts/{id}	Delete a post (requires auth)

=======
Access Swagger UI
Navigate to the following URLs:

Swagger UI:
http://localhost:8080/swagger-ui.html

OpenAPI JSON/YAML:
http://localhost:8080/v3/api-docs

=============================
Note: ENUMS:
post types = THINGS_TO_DO, THINGS_TO_DO_RAINY_DAY, THINGS_TO_DO_WINTER etc.
post styles=LISTICLE, ARTICLE_WITH_MULTI_H2

english is the default language (in the context of Article and Attraction table)
--

Create a new post in Wordpress
- new post service: input = destination (country, region, city etc.), language=(en etc.), post_type (e.g. THINGS_TO_DO), post_style (e.g. ARTICLE_WITH_MULTI_H2 etc.), target website name
 - content aggregation service: (aggregate data from mongodb based on service request)
  - get the destination record from the mongo destination table. 
  - get the data from attractionheader and attraction table. (an attractionheader belongs to a destination, an attraction maps to a attractionheader (use language code that comes from request parameter of the service) )
  - fetch related metadata - category, tags, author - from their respective mongo tables
    -- logic for fetching: use destination as the category


- content builder service: Generates post body (without intro/ outro)
  input = list of attractions, destination details (from mongo destination table), post type (e.g. listicle - use enum etc.)
  - content formatting into an article (use wordpress gutenburg tags, use html tags as fallback) :
    - loop over all the attractions in a list 
      - wrap title of attraction in a h2 tag. 
      - wrap description in a paragraph tag.
      --- break the paragraph with a line break if it is longer than 2 lines
  - create/update mongo ArticleHeader and Article table (must update the language code) with the generated post body. Article status for the particular post type (e.g. THINGS_TO_DO) should be changed GENERATED.

- build Post service: body, intro, outro, title

    buildArticle: getIntroOutro and combine it with the post body:
  - intro, outro: fetch from Article mongo table (query should filter by language)

    buildTitle:
  - takes a keyword, post types, post style as an input (this could be supplied as a destination or a combination thereof)
  - title: Title will have a title_body, prefix and a postfix (comes from their own Constants class). build title_body using a template format as defined as a constant in a TitleTemplateConstants class.
    -- to create a Title: Combine prefix+ title_body + postfix and then just replace the 'keyword' from the title_body template.
  - for a listicle article_style: count the number of attractions in the list and prefix it to the title to get the finalTitle

 - validate category and tag
    - Create a category if it doesnt exist (check using wordpress api to find by name/slug). Update the mongo category table with the wp category id
  - Create a tag if it doesnt exist (same logic as category). Update the mongo tag table with the wp tag id

  - build Post meta: url, author
   - slug: category+ post types + destination
   - author: rerieve a random author from author table (must filter by the languange code)
   - final url = 'https://' + websitename (from website mongo table) + slug

   to get website meta data e.g. connection properties - look up in the website mongo table

Get Images:
- pass attraction name or destination name to search, and a flag wether its a featured image or not
- download images (from pixabay, pexel etc.) and resize them to a smaller dimension
- check if the image already exists in mongodb WPImage table (wordpress id should exist if search an image by search term (name)), attraction header or article header table.
- if the image doesnt exist in mongodb, query the wp api and see if image already exists.
 - if yes collect the wordpress id, if not upload the image using wordpress api for each attraction
- update the mongo table with the wordpress image id
- if the image is a featured image, update the article/article header table with the received id.
- if the image is a attraction image, update the attractionheader table with the image id.
- Create Image attribution and update the same in Mongodb entity/table named ImageAttribution

- publish/schedule a post - Wordpress API
  - create/update mongo ArticleHeader and Article table (must update the language code) with the generated post body. Article status should be changed to SCHEDULED.
   - use metadata such title, url, category, posts, writer etc. If posts is null or blank then dont pass it.
  - Use the scheduling logic as the publish date for wordpress api
  
  - scheduling logic:
  count the number of posts (Article/ArticleHeader table) which are already in scheduled status for that website. (can be eaasily found from the article table = publishedDate field if it is in future from current date)
  read configurate property days in future - add current day + days in future to spread out articles to be scheduled.
  maxPostsPerDay - read this configurable property from a java constants file and match it against the count of the posts already scheduled. Exclude those days from schedule where the already scheduled count exceeds. Schedule these articles on other dates, if no dates are available within the range (days in future) then go beyond the range and schedule.

=======================
Side/Exception flows:
- article already scheduled or published.
  -- track which got published and which not

republish
- Force publish an article already scheduledd or published
- (use slug)

Article status checker service
- check if an article that was scheduled to be published on a particular date is published or not
  -- use wordpress api to do this.
  -- if already published then use the returned post_id and update in the article/article header table.

=======================



