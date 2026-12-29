namespace Il2Cpp {
    public class ModProject {
        public class ProjectData {
            public string name {get;set;}
            public string author {get;set;}
            public string ver {get;set;}
            public string soleID {get;set;}
            public string desc {get;set;}
        }
    }
    public class ModExportData {
        public class Data {public ModProject.ProjectData projectData {get;set;}}
    }
}
