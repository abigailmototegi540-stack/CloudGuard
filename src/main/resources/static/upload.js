document.querySelectorAll("form[data-secure-upload]").forEach(form=>form.addEventListener("submit",async event=>{
 event.preventDefault();
 const button=form.querySelector("button");button.disabled=true;
 try{
  const token=document.querySelector('meta[name="_csrf"]').content;
  const header=document.querySelector('meta[name="_csrf_header"]').content;
  const response=await fetch(form.action,{method:"POST",body:new FormData(form),headers:{[header]:token},credentials:"same-origin"});
  if(!response.ok)throw new Error("Upload failed ("+response.status+")");
  window.location.assign(response.url);
 }catch(error){window.alert(error.message);button.disabled=false;}
}));