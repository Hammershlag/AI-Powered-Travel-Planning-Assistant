package com.travelaide.api.linkup;

import com.travelaide.utils.jsonschema.SchemaDescription;

@SchemaDescription("Arguments for Linkup search")
public class Args {
  @SchemaDescription("The search query string")
  public String q;

  @SchemaDescription("Search depth: standard or deep")
  public Depth depth;

  @SchemaDescription("Output type: searchResults or sourcedAnswer")
  public OutputType outputType;
}
