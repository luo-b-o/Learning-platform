package com.learning.platform.service;

import com.learning.platform.model.Post;

import java.util.List;

public interface PostService {

    Post getById(Long id);

    List<Post> listPosts(Integer type, Long courseId, Long sectionId, Long groupId);

    Post createPost(Post post);
}
