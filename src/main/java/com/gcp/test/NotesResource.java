package com.gcp.test;

import com.gcp.model.Note;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestForm;

import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;

@Path("/")
public class NotesResource {

    @Inject
    Firestore firestore;

    // Inject the Qute template defined in src/main/resources/templates/taskTemplate.html
    @Inject
    Template taskTemplate;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getPage() {
        return taskTemplate.data("notes", getListOfNotes() );
    }

    @POST
    @Path("createNote")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance create(@RestForm String title, @RestForm String description) {

        //Create a note
        Note note = new Note();
        note.title = title;
        note.description = description;
        note.creationTime = GregorianCalendar.getInstance().getTime();

        //Store the note
        firestore.collection("notes").document().set(note);

        return taskTemplate.data("notes", getListOfNotes());
    }

    @POST
    @Path("deleteNote")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance deleteNote(@RestForm("title") String title) {
        System.out.println("Delete note:" + title);

        try{
            QuerySnapshot querySnapshot = firestore.collection("notes")
                    .whereEqualTo("title", title)
                    .get()
                    .get(); // Blocks until query completes

            List<QueryDocumentSnapshot> documents = querySnapshot.getDocuments();

            if (documents.isEmpty()) {
                System.out.println("No documents found.");
            }

            // 2. Prepare Batch: Efficiently delete multiple docs
            WriteBatch batch = firestore.batch();

            for (QueryDocumentSnapshot document : documents) {
                // Queue the delete operation for this specific document Reference
                System.out.println("Deleting...");
                batch.delete(document.getReference());
            }

            // 3. Commit: Execute all deletes in one go
            batch.commit().get(); // Blocks until commit completes
        }catch (Exception e){
            e.printStackTrace();
        }

        return taskTemplate.data("notes", getListOfNotes());
    }

    private List<Note> getListOfNotes() {
        System.out.println("Getting notes...");
        try{
            Thread.sleep(200);

            ApiFuture<QuerySnapshot> query = firestore.collection("notes").get();
            QuerySnapshot querySnapshot = query.get();
            List<QueryDocumentSnapshot> documents = querySnapshot.getDocuments();
            return new ArrayList<>(documents.stream()
                    .map(doc -> doc.toObject(Note.class)).toList());

        }catch (Exception e){
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /*@GET
    @Path("notes")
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
    @Path("notes")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createNote(Note note) {
        note.creationTime = GregorianCalendar.getInstance().getTime();
        firestore.collection("notes").document().set(note);
        return Response.created(URI.create("/notes")).build();
    }*/

}
