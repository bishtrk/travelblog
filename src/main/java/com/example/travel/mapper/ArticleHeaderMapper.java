package com.example.travel.mapper;

import com.example.travel.model.ArticleHeader;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ArticleHeaderMapper {

    /**
     * Merges non-null fields from 'source' into 'target'.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateArticleHeader(ArticleHeader source, @MappingTarget ArticleHeader target);
}

/**
 * Explanation:

componentModel = "spring" integrates with Spring Boot’s dependency injection.
@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE) means only non-null fields from source will overwrite fields in target.
void updateArticleHeader(ArticleHeader source, @MappingTarget ArticleHeader target) merges source → target.
 */