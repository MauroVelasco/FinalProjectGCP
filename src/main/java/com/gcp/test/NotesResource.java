package com.gcp.test;

import com.gcp.model.Note;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

@Path("/notes")
public class NotesResource {

    @Inject
    Firestore firestore;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listNotes() {
        try{
            ApiFuture<QuerySnapshot> query = firestore.collection("notes").get();
            QuerySnapshot querySnapshot = query.get();
            List<QueryDocumentSnapshot> documents = querySnapshot.getDocuments();
            List<Note> notes = documents.stream()
                    .map(doc -> doc.toObject(Note.class)).toList();

            return Response.ok().entity(notes).build();
        }catch (Exception e){
            e.printStackTrace();
            return Response.serverError().build();
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createNote(Note note) {
        note.creationTime = GregorianCalendar.getInstance().getTime();
        firestore.collection("notes").document().set(note);
        return Response.created(URI.create("/notes")).build();
    }

    @DELETE
    @Path("/{title}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteNote(@PathParam("title") String title) {
        try{
            QuerySnapshot querySnapshot = firestore.collection("notes")
                    .whereEqualTo("title", title)
                    .get()
                    .get(); // Blocks until query completes

            List<QueryDocumentSnapshot> documents = querySnapshot.getDocuments();

            if (documents.isEmpty()) {
                return Response.noContent().entity("documents not found").build();
            }

            // 2. Prepare Batch: Efficiently delete multiple docs
            WriteBatch batch = firestore.batch();

            for (QueryDocumentSnapshot document : documents) {
                // Queue the delete operation for this specific document Reference
                batch.delete(document.getReference());
            }

            // 3. Commit: Execute all deletes in one go
            batch.commit().get(); // Blocks until commit completes

            return Response.noContent().entity(documents.size() + " documents deleted").build();
        }catch (Exception e){
            e.printStackTrace();
            return Response.serverError().build();
        }
    }

}
