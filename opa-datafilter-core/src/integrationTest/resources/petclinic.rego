package petclinic.authz

import rego.v1

default allow := false

allow if {
  input.method == "GET"
  input.path[0] == "pets"
  name := input.path[1]
  some pet in allowed
  pet.name == name
}

allow if {
  input.method == "GET"
  input.path == ["pets"]
  some pet in allowed
}

allowed contains pet if {
  pet := data.pets[_]
  pet.owner == input.subject.user
}

allowed contains pet if {
  pet := data.pets[_]
  pet.veterinarian == input.subject.user
  pet.clinic == input.subject.location
}
